# 🚚 Entregue Já

**Sistema de apoio a empresas e entregadores terceirizados**

Plataforma web e mobile para gerenciamento, organização e acompanhamento de entregas de última milha.

## 📖 Sobre o projeto

O **Entregue Já** é uma solução desenvolvida para auxiliar empresas e entregadores terceirizados na gestão de operações logísticas, centralizando informações relacionadas às entregas, aos profissionais responsáveis, às rotas e aos comprovantes de entrega.

A plataforma disponibiliza interfaces específicas para empresas e entregadores, permitindo que cada perfil acompanhe e execute suas atividades de maneira integrada. O sistema busca reduzir a dependência de controles manuais, facilitar a comunicação operacional e melhorar a organização das entregas de última milha (*last-mile delivery*).

O projeto foi desenvolvido individualmente como Trabalho de Conclusão de Curso (TCC) do Bacharelado em Sistemas de Informação da Faculdade de Apucarana (FAP).

## 🎯 Objetivos

- Centralizar o gerenciamento de entregas em uma única plataforma.
- Facilitar o vínculo entre empresas e entregadores terceirizados.
- Permitir o acompanhamento dos estados das entregas.
- Auxiliar a visualização de rotas e a navegação até os destinos.
- Registrar comprovantes e manter um histórico das operações.
- Disponibilizar indicadores para acompanhamento da operação logística.

## ✨ Funcionalidades

### 🏢 Perfil da empresa

- Cadastro e autenticação de empresas.
- Dashboard com indicadores operacionais.
- Cadastro, edição e acompanhamento de entregas.
- Gerenciamento de entregadores vinculados.
- Atribuição de entregas aos profissionais responsáveis.
- Consulta de histórico, detalhes e comprovantes de entregas.
- Gerenciamento de notificações e preferências.
- Consulta de planos, assinaturas e limites de utilização.

### 🛵 Perfil do entregador

- Cadastro e autenticação de entregadores.
- Dashboard com resumo das atividades.
- Visualização das entregas atribuídas.
- Consulta de endereços, mapas e rotas.
- Navegação com orientações por voz.
- Atualização do estado das entregas.
- Registro fotográfico de comprovantes e tentativas de entrega.
- Leitura de QR Code em fluxos compatíveis.
- Consulta do histórico de entregas.
- Gerenciamento de perfil e notificações.

### ⚙️ Recursos técnicos

- API REST para comunicação entre frontend e backend.
- Autenticação baseada em JWT e controle de acesso por perfil.
- Proteção de senhas com BCrypt.
- Geolocalização, geocodificação e serviços de roteirização.
- Notificações push por Firebase Cloud Messaging (FCM).
- Armazenamento de arquivos e comprovantes em Cloudflare R2.
- Integração com Mercado Pago para pagamentos de assinaturas via Pix (sujeita à configuração e validação das credenciais).
- Controle de concorrência na atribuição de entregas.

## 🛠️ Tecnologias utilizadas

| Tecnologia | Finalidade |
| --- | --- |
| Flutter / Dart | Desenvolvimento das interfaces web e mobile |
| Java 21 | Linguagem do backend |
| Spring Boot | Desenvolvimento da API REST e regras de negócio |
| Spring Security / JWT | Autenticação e autorização |
| Spring Data JPA / Hibernate | Acesso e persistência de dados |
| MySQL | Banco de dados relacional |
| Google Maps / Routes API | Mapas, localização e rotas |
| Firebase Cloud Messaging | Notificações push |
| Cloudflare R2 | Armazenamento de arquivos e comprovantes |
| Mercado Pago | Integração de pagamentos via Pix |
| Maven | Gerenciamento de dependências do backend |
| Railway | Hospedagem do backend e banco de dados |
| Netlify | Hospedagem do frontend web |
| Git / GitHub | Controle de versão |

## 🏗️ Arquitetura do sistema

A aplicação utiliza uma arquitetura cliente-servidor, com separação entre a camada de apresentação, as regras de negócio e a persistência dos dados.

O frontend Flutter se comunica com a API REST em Spring Boot por HTTP, utilizando JWT nas operações autenticadas. O backend acessa o MySQL e integra serviços externos para armazenamento, notificações, rotas e pagamentos.

- **Frontend:** interfaces, gerenciamento de estado, permissões do dispositivo e consumo da API.
- **Backend:** regras de negócio, autenticação, validações, persistência e integrações externas.
- **Banco de dados:** armazenamento dos registros relacionais da aplicação.
- **Serviços externos:** mapas, rotas, notificações, arquivos e pagamentos.

## 🔐 Segurança

O sistema utiliza autenticação por tokens JWT, armazenamento de senhas com BCrypt e restrições de acesso de acordo com os perfis de usuário. O backend também contempla validações das operações e mecanismos para evitar que atribuições concorrentes sobrescrevam o entregador responsável.

Credenciais de banco de dados, segredos JWT, tokens de pagamento e chaves privadas de serviços externos devem ser configurados fora do código versionado. Chaves de mapas utilizadas no cliente devem possuir as restrições apropriadas de aplicação e API.

## 🚀 Como executar localmente

### Pré-requisitos

- Flutter SDK e Dart.
- JDK 21.
- Maven (ou Maven Wrapper, quando disponível).
- MySQL em execução.
- Git.
- Chrome para execução web ou ambiente Android configurado para execução mobile.

Também são necessárias configurações dos serviços externos para utilizar recursos como mapas, notificações, armazenamento e pagamentos.

### 1. Backend — Spring Boot

Acesse a pasta que contém o arquivo `pom.xml`. Crie um banco de dados MySQL para o projeto e configure as variáveis de ambiente utilizadas pelo backend.

| Variável | Finalidade |
| --- | --- |
| `DB_URL` | URL JDBC do banco de dados |
| `DB_USERNAME` | Usuário do banco de dados |
| `DB_PASSWORD` | Senha do banco de dados |
| `JWT_SECRET` | Segredo utilizado para assinatura dos tokens JWT |
| `GOOGLE_ROUTES_API_KEY` | Chave de acesso ao serviço de rotas |
| `MERCADO_PAGO_ACCESS_TOKEN` | Token de acesso à integração de pagamentos |

Configure também as credenciais de Firebase, Cloudflare R2 e SMTP, conforme as propriedades do backend. Consulte o arquivo `application.properties` para verificar todas as configurações exigidas pelo ambiente.

Inicie o servidor:

```bash
mvn spring-boot:run
```

Por padrão, a API local utiliza a porta `8080`.

### 2. Frontend — Flutter

Acesse a pasta que contém o arquivo `pubspec.yaml` e instale as dependências:

```bash
flutter pub get
```

Configure a URL da API para apontar para o backend local e ajuste as configurações de Firebase e Google Maps para o ambiente utilizado.

Para executar no navegador:

```bash
flutter run -d chrome
```

Para executar em um dispositivo ou emulador Android conectado:

```bash
flutter run
```

> Em um emulador Android padrão, o backend executado na máquina hospedeira geralmente é acessado por `http://10.0.2.2:8080`, em vez de `localhost`.

## 🧪 Testes e qualidade de código

O backend contempla testes de integração com Spring Boot, MockMvc, Testcontainers e MySQL, incluindo cenários de atribuição concorrente de entregadores. Para executar os testes, mantenha o Docker disponível quando exigido pelos Testcontainers:

```bash
mvn test
```

No frontend, a análise estática pode ser executada com:

```bash
flutter analyze
```

## ☁️ Implantação

A implantação do projeto foi estruturada com os seguintes serviços:

| Componente | Plataforma |
| --- | --- |
| Frontend web | Netlify |
| Backend | Railway |
| Banco de dados | MySQL / Railway |
| Armazenamento de arquivos | Cloudflare R2 |
| Notificações push | Firebase Cloud Messaging |

## 🎓 Contexto acadêmico

- **Instituição:** Faculdade de Apucarana (FAP)
- **Curso:** Bacharelado em Sistemas de Informação
- **Trabalho:** Entregue Já — Sistema de Apoio a Empresas e Entregadores Terceirizados
- **Orientador:** Prof. Esp. Felipe Gustavo da Silva

## 👨‍💻 Autor

**Erick Felipe Fernandes**

Desenvolvimento full stack, arquitetura da aplicação, implementação das regras de negócio, integrações externas, testes, implantação e documentação técnica do projeto.

---

**Entregue Já** — Tecnologia aplicada à gestão de entregas.
