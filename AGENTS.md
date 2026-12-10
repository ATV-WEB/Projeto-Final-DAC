# AGENTS.md — Diretrizes de Desenvolvimento para Agentes de IA (Projeto DAC)

Este arquivo define as regras arquiteturais, restrições tecnológicas, fronteiras de escopo e divisão de responsabilidades para qualquer agente de IA (Cursor, Copilot, Claude, Gemini, Windsurf, etc.) operando neste repositório.

---

## 1. Visão Geral do Sistema
Sistema distribuído de gestão de cobranças do tipo **PIX** integrado ao gateway **ASAAS (Sandbox)**, composto por **3 serviços containerizados**:
1. **`charge-manager`**: Aplicação principal dividida estritamente em 3 camadas (`api`, `business`, `infra`). Gerencia clientes, cobranças, persistência e notificações. Nunca se comunica diretamente com o ASAAS.
2. **`charge-proxy`**: Serviço intermediário que isola o `charge-manager` do ASAAS, traduzindo regras externas para regras de domínio do sistema.
3. **`postgres`**: Banco de dados relacional PostgreSQL.

**Fora de escopo permanente:** Cobranças por cartão de crédito ou boleto. O sistema opera **exclusivamente com PIX**.

---

## 2. Escopo Atual: Iteração I1 (Foco Estrito)

### O que DEVE ser implementado agora (I1):
- **Infraestrutura Docker Swarm:** 3 imagens Docker (`postgres`, `charge-manager`, `charge-proxy`) orquestradas via `stack.yml`.
- **Rota Funcional Ponta-a-Ponta (Smoke Test / Fluxo I1):** Uma rota HTTP REST no `charge-manager` que atravessa todas as camadas (`api` $\rightarrow$ `business` $\rightarrow$ `charge-proxy` via SOAP $\rightarrow$ `business` $\rightarrow$ `infra` via JDBC $\rightarrow$ `PostgreSQL`) e retorna confirmação dos dados gravados e da comunicação entre serviços.
- **Persistência Base:** Esquema inicial do banco criado automaticamente via **Flyway** ou **`schema.sql`**, utilizando **JDBC puro** com transações explícitas.

### O que DEVE ficar em aberto (NÃO implementar lógica real na I1):
- **Iteração I2 (Deixar apenas interfaces/stubs estruturados):**
  - Chamadas reais à API Sandbox do ASAAS via OpenFeign (`POST /payments`).
  - Recebimento real de eventos de Webhook do ASAAS validando o header `asaas-access-token` contra o `authToken` configurado no Webhook. O ASAAS não envia autenticação Bearer nesse fluxo; ver a justificativa e a referência oficial no README.
- **Iteração I3 (Deixar apenas interfaces/stubs estruturados):**
  - Regras completas de negócio de cadastro de cliente (`f1`), geração de PIX (`f3`), cancelamento de cobrança (`m5`), máquina de estados (`PENDING`, `REGISTERED`, `CANCELED`, `PAID` - `f4`), padrão **Observer** (`m8`) entre Proxy e Manager, e envio real de e-mails via **Java Mail** (`f5`).

---

## 3. Regras Inegociáveis (Restrições Técnicas)

Ao gerar ou modificar código, o agente **DEVE** obedecer rigorosamente a estas regras:

1. **Orquestração Docker:** Utilizar **exclusivamente Docker Swarm (`stack.yml`)**. **NUNCA** criar ou sugerir `docker-compose.yml`.
2. **Persistência JDBC Pura (`m1`, `m2`, `m7`):**
   - Utilizar **PostgreSQL** + **Flyway** (ou `schema.sql`).
   - Utilizar **JDBC puro** (`DataSource`, `Connection`, `PreparedStatement`, `ResultSet`).
   - **PROIBIDO** usar Spring Data JPA, Hibernate ou ORMs.
   - Toda operação de escrita deve gerenciar transações explicitamente: `connection.setAutoCommit(false)`, `connection.commit()` no sucesso e `connection.rollback()` em caso de exceção.
3. **Arquitetura em 3 Camadas no `charge-manager` (`m3`):**
   - Pacotes obrigatórios: `api`, `business`, `infra`.
   - `api` (Controllers/DTOs) só pode chamar `business`. **NUNCA** importar classes de `infra` dentro de `api`.
4. **Protocolos de Comunicação:**
   - `charge-manager` $\leftrightarrow$ `charge-proxy`: **SOAP (JAX-WS)** com contrato WSDL próprio do sistema.
   - `charge-proxy` $\rightarrow$ `ASAAS`: **OpenFeign** (preparado como stub/configuração na I1).
   - Notificações por e-mail: **Java Mail** (`spring-boot-starter-mail`, preparado como stub/mock na I1).
5. **Stack Base:** Java (17+), Spring Framework / Spring Boot e Apache Tomcat.

---

## 4. Divisão de Tarefas e Fronteiras dos Agentes

Cada agente deve atuar prioritariamente dentro do escopo designado ao seu respectivo integrante, respeitando os contratos de integração entre módulos:

### 1. Emanuel Franklyn — Infraestrutura Docker Swarm & Dependências Externas
- **Diretórios/Arquivos:** `stack.yml`, `charge-manager/Dockerfile`, `charge-proxy/Dockerfile`, `.env.example`, `README.md`, configurações/stubs de OpenFeign (ASAAS), autenticação do Webhook via `asaas-access-token` e Java Mail.
- **Responsabilidades:**
  - Garantir que `docker stack deploy -c stack.yml <nome-stack>` suba os 3 serviços em rede `overlay` interna.
  - Configurar variáveis de ambiente para descoberta de serviços (`charge-proxy` e `postgres`).
  - Isolar dependências externas (ASAAS Sandbox e servidor SMTP) por meio de interfaces/stubs para que não impeçam o funcionamento da I1.
  - Manter o `README.md` atualizado com comandos de build, deploy no Swarm e teste `curl` da rota da I1.

### 2. Emmanuel Florêncio — Serviço `charge-proxy` (SOAP JAX-WS)
- **Diretórios/Arquivos:** Módulo `charge-proxy/**`.
- **Responsabilidades:**
  - Implementar o servidor **SOAP (JAX-WS)** rodando na porta `8081` com WSDL exposto (ex: `/ws/chargeProxy.wsdl`).
  - Criar modelos de domínio próprios do sistema (isolando totalmente os modelos/regras do ASAAS).
  - Implementar a operação SOAP funcional da I1 que recebe dados do `charge-manager`, valida regras internas e devolve resposta XML válida.
  - Deixar pacotes estruturados (`webhook`, `observer`) com marcadores `TODO: I2` e `TODO: I3`.

### 3. José Wilson — Camada `infra` do `charge-manager` (JDBC & PostgreSQL)
- **Diretórios/Arquivos:** `charge-manager/src/main/java/.../infra/**`, `charge-manager/src/main/resources/db/migration/**` (ou `schema.sql`).
- **Responsabilidades:**
  - Criar os scripts de versionamento do banco PostgreSQL (`clientes`, `cobrancas` e tabelas de apoio).
  - Implementar o gerenciador de conexões e controle explícito de transações JDBC (`setAutoCommit(false)`, `commit()`, `rollback()`).
  - Implementar os repositórios/DAOs JDBC (`CobrancaJdbcRepository`, `ClienteJdbcRepository`) com operações de inserção e consulta usadas na rota ponta-a-ponta da I1.

### 4. Maria Clara — Camadas `api` e `business` do `charge-manager`
- **Diretórios/Arquivos:** `charge-manager/src/main/java/.../api/**`, `charge-manager/src/main/java/.../business/**`.
- **Responsabilidades:**
  - Estruturar os pacotes `api` e `business` respeitando o isolamento das 3 camadas.
  - Implementar o **Cliente SOAP (JAX-WS)** dentro de `business` para consumir o WSDL do `charge-proxy`.
  - Expor a rota REST da I1 (ex: `POST /api/v1/cobrancas/teste-i1`) na camada `api` que orquestra: validação $\rightarrow$ chamada SOAP ao `charge-proxy` $\rightarrow$ persistência via camada `infra` $\rightarrow$ resposta HTTP consolidada.
  - Deixar endpoints/serviços de cadastro de cliente, cobrança PIX real e callback Observer marcados com `TODO: I3`.

---

## 5. Checklist de Validação Antes de Concluir Qualquer Tarefa (I1)
- [ ] Nenhum arquivo `docker-compose.yml` foi criado.
- [ ] Nenhuma anotação `@Entity`, `JpaRepository` ou dependência Hibernate foi adicionada.
- [ ] A camada `infra` utiliza `setAutoCommit(false)`, `commit()` e `rollback()` explicitamente.
- [ ] A comunicação entre `charge-manager` e `charge-proxy` ocorre via SOAP (JAX-WS).
- [ ] O fluxo da rota da I1 funciona de ponta a ponta sem depender de credenciais reais do ASAAS ou servidor SMTP externo.
---

## 6. Estrutura inicial existente no repositório

O repositório já contém um build Maven multi-módulo:

```text
pom.xml                         # agregador e versões comuns
charge-manager/                 # API, business e infra do manager
charge-proxy/                   # serviço intermediário SOAP
stack.yml                       # definição para Docker Swarm
```

- `charge-manager` e `charge-proxy` usam Java 17, Spring Boot 3.3.x e empacotam JAR executável. `charge-manager` inclui Web, JDBC, PostgreSQL, Actuator e Java Mail. `charge-proxy` inclui Spring Web Services, Actuator e o stub OpenFeign do ASAAS.
- `api`, `business`, `infra`, `webhook` e `observer` são os pacotes de extensão iniciais; `.gitkeep` mantém no Git pacotes ainda vazios.
- A configuração de runtime fica em `src/main/resources/application.yml`; segredos e valores locais devem vir do ambiente e nunca ser versionados. `.env.example` é apenas um modelo.
- `LoggingEmailNotificationService` é um mock local e não envia e-mails. O cliente Feign e a configuração de token são stubs: não devem ser ativados como integração externa até I2.
- Dockerfiles usam o contexto da raiz (`docker build -f charge-manager/Dockerfile -t charge-manager:local .`, equivalente para `charge-proxy`). A stack publica 8080/8081 e mantém os dados do PostgreSQL em volume nomeado.
- A rota ponta a ponta I1, o contrato/servidor/cliente SOAP e o esquema/DAOs JDBC continuam sob responsabilidade dos integrantes listados acima; não presumir que o esqueleto fornece esses fluxos.

## 7. Build e testes automatizados

- Build e testes de todos os módulos: `mvn clean verify`.
- Executar apenas os testes: `mvn test`.
- Cada módulo deve manter seus testes em `src/test/java`, sem exigir credenciais ASAAS, SMTP ou PostgreSQL para os testes unitários iniciais.
- A validação estática da stack pode ser feita com `docker stack config -c stack.yml`. Para deploy real, o daemon precisa estar acessível e o nó deve estar inicializado como manager Swarm. Não criar `docker-compose.yml`.

## 8. Sequência de trabalho e responsabilidade pela integração

Quando houver uma pessoa trabalhando de cada vez, siga esta ordem: José Wilson (schema/infra JDBC), Emmanuel Florêncio (servidor SOAP/contrato do Proxy), Maria Clara (rota REST e orquestração) e, após as três entregas, Emanuel Franklyn (integração final).

Emanuel Franklyn fará a última rodada de build, testes, validação de execução/deploy no Docker Swarm e teste ponta a ponta, corrigindo ajustes de configuração e compatibilidade necessários. Cada responsável continua obrigado a cumprir os critérios de aceite e documentar os contratos da própria área; ninguém precisa resolver falhas em módulos fora do seu escopo. A implementação funcional da rota e sua orquestração seguem sendo responsabilidade de Maria, e as correções específicas são encaminhadas ao responsável pela camada correspondente.
