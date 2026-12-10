# Contexto Global do Projeto Final de DAC (Foco: Iteração I1)

Este documento fornece o contexto arquitetural e as diretrizes gerais para os agentes de IA que auxiliarão cada membro da equipe na implementação do sistema de cobranças PIX integrado ao ASAAS.

## 1. Objetivo da Iteração I1 (Foco Atual)
Entregar a fundação completa da infraestrutura e arquitetura do sistema:
- **3 módulos/serviços ativos via Docker Swarm (`stack.yml`, proibida a utilização de `docker-compose`)**:
  1. Banco de Dados (`PostgreSQL`)
  2. `Charge Manager`
  3. `Charge Proxy`
- **Uma rota funcional de ponta a ponta (Smoke Test / Health & Flow Check)** passando por todas as camadas do `Charge Manager` (`api` -> `business` -> `infra`), comunicando-se com o `Charge Proxy` (via SOAP/JAX-WS) e persistindo/consultando dados reais no `PostgreSQL` (via JDBC puro com controle transacional explícito e esquema criado por Flyway ou `schema.sql`).
- **Repositório Git**: Estrutura inicial limpa, `README.md` com instruções de build, deploy no Swarm e teste da rota da I1, além de preparação para tag/branch `i1`.

## 2. Escopo em Aberto (Iterações Futuras - NÃO IMPLEMENTAR AGORA, APENAS DEIXAR ESTRUTURADO/EXTENSÍVEL)
- **Iteração I2 (Em Aberto)**: Integração real com a API Sandbox do ASAAS via OpenFeign (criação de cobrança PIX avulsa) e implementação do endpoint de Webhook no Charge Proxy, validando o header `asaas-access-token` contra o `authToken` configurado no ASAAS. O provedor não envia Bearer nesse fluxo; a divergência com a redação original do requisito está documentada no README.
- **Iteração I3 (Em Aberto)**: Regras de negócio completas no Charge Manager (cadastro de cliente, criação/atualização/cancelamento de cobranças PIX, atualização de status `PENDING`, `REGISTERED`, `CANCELED`, `PAID`), padrão Observer entre Proxy e Manager, e envio de e-mails de notificação via Java Mail.

## 3. Tecnologias Obrigatórias
- **Linguagem / Runtime**: Java (17 ou 21) + Spring Framework (Spring Boot / Spring Web / Spring WS) + Tomcat Apache Server (embutido ou containerizado).
- **Persistência**: JDBC puro (`DataSource` / `Connection` com `setAutoCommit(false)`, `commit()`, `rollback()`), PostgreSQL, e versionamento de esquema via **Flyway** ou **`schema.sql`**. *(Atenção: Não utilizar Spring Data JPA/Hibernate para atender rigorosamente aos requisitos m1 e m2).*
- **Comunicação Interna**: SOAP (JAX-WS) entre `Charge Manager` (cliente SOAP) e `Charge Proxy` (servidor SOAP).
- **Comunicação Externa (I2/I3 - Stub/Interface na I1)**: OpenFeign (para ASAAS) e Java Mail (para notificações).
- **Infraestrutura**: Docker (3 imagens distintas) orquestradas exclusivamente via **Docker Swarm** (`stack.yml`).

## 4. Divisão de Responsabilidades da Equipe
1. **Emanuel Franklyn**: Infraestrutura Docker, Docker Swarm (`stack.yml`), Dockerfiles (Manager, Proxy, Postgres), configuração de redes overlay, variáveis de ambiente, stubs/interfaces de integração externa (ASAAS/OpenFeign, Webhook e Java Mail) e documentação de deploy (`README.md`).
2. **Emmanuel Florêncio**: Serviço **Charge Proxy** (Servidor SOAP JAX-WS, exposição de WSDL, contratos XML/XSD, camada de tradução de regras e endpoint de health/teste que responde ao Charge Manager na I1).
3. **José Wilson**: Camada de **Persistência e Infraestrutura (`infra`) do Charge Manager** (Banco PostgreSQL, scripts de migration Flyway/`schema.sql`, gerenciamento de conexões JDBC, controle explícito de transações `commit`/`rollback` e DAOs/Repositórios JDBC).
4. **Maria Clara**: Camadas **`api` e `business` do Charge Manager** (Controllers REST de entrada, DTOs, regras de negócio da rota ponta-a-ponta da I1, cliente SOAP JAX-WS para consumir o Charge Proxy e orquestração entre `api` -> `business` -> `infra`).

## 5. Ordem de execução e integração final

Como o trabalho será feito por uma pessoa de cada vez, a ordem recomendada é:

1. **José Wilson**: concluir esquema, conexão/transações JDBC e DAOs necessários para a I1.
2. **Emmanuel Florêncio**: concluir o endpoint SOAP, WSDL e contrato do Charge Proxy para a I1.
3. **Maria Clara**: implementar a rota REST e orquestrar os contratos entregues pelo Proxy e pela camada `infra`.
4. **Emanuel Franklyn**: após as três entregas, receber o projeto para uma rodada final de integração. Ele executará build, testes, deploy/validação no Docker Swarm e o fluxo ponta a ponta, fazendo os ajustes de integração necessários.

Cada integrante deve cumprir os critérios de aceite do seu escopo e deixar claros os contratos, propriedades e comandos necessários para o próximo responsável. Não é necessário assumir correções fora da própria área: incompatibilidades entre módulos, ajustes de execução e a validação integrada ficam para a rodada final do Emanuel. Essa etapa final valida a I1; não amplia o escopo para implementar funcionalidades de I2/I3.
