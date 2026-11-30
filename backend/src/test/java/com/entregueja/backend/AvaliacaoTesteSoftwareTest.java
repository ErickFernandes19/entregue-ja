package com.entregueja.backend;

import com.entregueja.backend.controller.EntregaController;
import com.entregueja.backend.entity.Assinatura;
import com.entregueja.backend.entity.Empresa;
import com.entregueja.backend.entity.Entrega;
import com.entregueja.backend.entity.Usuario;
import com.entregueja.backend.repository.AssinaturaRepository;
import com.entregueja.backend.repository.EmpresaRepository;
import com.entregueja.backend.repository.EntregaRepository;
import com.entregueja.backend.repository.PagamentoAssinaturaRepository;
import com.entregueja.backend.repository.TentativaEntregaRepository;
import com.entregueja.backend.repository.UsuarioRepository;
import com.entregueja.backend.service.AssinaturaService;
import com.entregueja.backend.service.FirebasePushService;
import com.entregueja.backend.service.JwtService;
import com.entregueja.backend.service.NotificacaoService;
import com.entregueja.backend.service.R2StorageService;
import io.jsonwebtoken.security.SignatureException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AvaliacaoTesteSoftwareTest {

    private static final Long EMPRESA_ID = 10L;
    private static final Long ENTREGA_ID = 20L;
    private static final Long ENTREGADOR_ID = 30L;
    private static final String EMAIL = "entregador@example.test";
    private static final String CHAVE_FICTICIA = "a".repeat(32);

    @Mock private EntregaRepository entregaRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private TentativaEntregaRepository tentativaEntregaRepository;
    @Mock private EmpresaRepository empresaRepository;
    @Mock private R2StorageService r2StorageService;
    @Mock private NotificacaoService notificacaoService;
    @Mock private FirebasePushService firebasePushService;
    @Mock private AssinaturaService assinaturaParaController;
    @Mock private AssinaturaRepository assinaturaRepository;
    @Mock private PagamentoAssinaturaRepository pagamentoRepository;
    @Mock private EntityManager entityManager;

    @InjectMocks private EntregaController entregaController;
    @InjectMocks private AssinaturaService assinaturaService;

    @AfterEach
    void limparAutenticacao() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Atribui entrega pendente a um entregador da empresa")
    void atribuiEntregaDisponivelAoEntregador() {
        // Preparar
        Usuario entregador = new Usuario();
        Entrega entrega = prepararEntregaPendente(entregador);
        when(entregaRepository.save(entrega)).thenReturn(entrega);

        // Agir
        ResponseEntity<?> resposta = entregaController.atribuirEntregador(
                ENTREGA_ID, Map.of("entregadorEmail", EMAIL));

        // Verificar
        assertEquals(HttpStatus.OK, resposta.getStatusCode());
        assertSame(entrega, resposta.getBody());
        assertSame(entregador, entrega.getEntregador());
        verify(entregaRepository).save(entrega);
    }

    @Test
    @DisplayName("Rejeita atribuição de entrega que já possui entregador")
    void rejeitaAtribuicaoDeEntregaComEntregador() {
        // Preparar
        Entrega entrega = prepararEntregaPendente(new Usuario());
        Usuario entregadorAtual = new Usuario();
        entregadorAtual.setId(31L);
        entrega.setEntregador(entregadorAtual);

        // Agir
        ResponseEntity<?> resposta = entregaController.atribuirEntregador(
                ENTREGA_ID, Map.of("entregadorEmail", EMAIL));

        // Verificar
        assertEquals(HttpStatus.BAD_REQUEST, resposta.getStatusCode());
        assertEquals(Map.of("mensagem", "Esta entrega já possui um entregador"), resposta.getBody());
        assertSame(entregadorAtual, entrega.getEntregador());
        verify(entregaRepository, never()).save(any(Entrega.class));
        verifyNoInteractions(notificacaoService, firebasePushService);
    }

    @Test
    @DisplayName("Valida JWT assinado com a chave esperada e retorna o ID da conta")
    void validaTokenJwtValido() {
        // Preparar
        JwtService jwtService = new JwtService(CHAVE_FICTICIA);
        String token = jwtService.gerarToken(EMPRESA_ID, "EMPRESA");

        // Agir
        Long contaId = jwtService.validarToken(token);

        // Verificar
        assertEquals(EMPRESA_ID, contaId);
    }

    @Test
    @DisplayName("Rejeita JWT assinado com outra chave")
    void rejeitaTokenJwtComAssinaturaInvalida() {
        // Preparar
        JwtService jwtService = new JwtService(CHAVE_FICTICIA);
        String token = new JwtService("b".repeat(32)).gerarToken(EMPRESA_ID, "EMPRESA");

        // Agir e verificar
        assertThrows(SignatureException.class, () -> jwtService.validarToken(token));
    }

    @Test
    @DisplayName("Agenda a troca de plano para o vencimento da assinatura")
    void agendaTrocaParaOutroPlanoPago() {
        // Preparar
        Assinatura atual = prepararAssinaturaVigente();
        LocalDateTime vencimento = atual.getDataVencimento();
        when(assinaturaRepository.save(atual)).thenReturn(atual);

        // Agir
        Assinatura resultado = assinaturaService.agendarTrocaPlano(
                EMPRESA_ID, Assinatura.Plano.PROFISSIONAL);

        // Verificar
        assertEquals(Assinatura.Plano.ESSENCIAL, resultado.getPlano());
        assertEquals(Assinatura.Plano.PROFISSIONAL, resultado.getPlanoAgendado());
        assertEquals(vencimento, resultado.getDataTrocaAgendada());
        verify(assinaturaRepository).save(atual);
    }

    @Test
    @DisplayName("Rejeita o agendamento do plano que já está ativo")
    void rejeitaAgendamentoDoMesmoPlano() {
        // Preparar
        Assinatura atual = prepararAssinaturaVigente();

        // Agir e verificar
        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> assinaturaService.agendarTrocaPlano(EMPRESA_ID, Assinatura.Plano.ESSENCIAL));

        // Verificar o estado após a rejeição
        assertEquals("O plano solicitado já está ativo.", erro.getMessage());
        assertNull(atual.getPlanoAgendado());
        assertNull(atual.getDataTrocaAgendada());
        verify(assinaturaRepository, never()).save(any(Assinatura.class));
    }

    private Entrega prepararEntregaPendente(Usuario entregador) {
        Empresa empresa = prepararEmpresa();
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("EMPRESA:" + EMPRESA_ID, null, List.of()));

        entregador.setId(ENTREGADOR_ID);
        entregador.setEmail(EMAIL);
        entregador.setEmpresa(empresa);
        when(usuarioRepository.findByEmail(EMAIL)).thenReturn(Optional.of(entregador));

        Entrega entrega = new Entrega();
        entrega.setId(ENTREGA_ID);
        entrega.setEmpresa(empresa);
        entrega.setStatus("PENDENTE");
        entrega.setEntregue(false);
        entrega.setCliente("Cliente de teste");
        when(entregaRepository.buscarPorIdComBloqueio(ENTREGA_ID)).thenReturn(Optional.of(entrega));
        return entrega;
    }

    private Assinatura prepararAssinaturaVigente() {
        prepararEmpresa();
        Assinatura assinatura = new Assinatura();
        assinatura.setTipoConta(Assinatura.TipoConta.EMPRESA);
        assinatura.setContaId(EMPRESA_ID);
        assinatura.setStatus(Assinatura.Status.ATIVA);
        assinatura.setPlano(Assinatura.Plano.ESSENCIAL);
        assinatura.setDataVencimento(LocalDateTime.now(ZoneId.of("America/Sao_Paulo")).plusDays(7));
        when(assinaturaRepository.findFirstByTipoContaAndContaIdAndStatusOrderByIdDesc(
                Assinatura.TipoConta.EMPRESA, EMPRESA_ID, Assinatura.Status.ATIVA))
                .thenReturn(Optional.of(assinatura));
        return assinatura;
    }

    private Empresa prepararEmpresa() {
        Empresa empresa = new Empresa();
        empresa.setId(EMPRESA_ID);
        when(entityManager.find(Empresa.class, EMPRESA_ID, LockModeType.PESSIMISTIC_WRITE))
                .thenReturn(empresa);
        return empresa;
    }
}
