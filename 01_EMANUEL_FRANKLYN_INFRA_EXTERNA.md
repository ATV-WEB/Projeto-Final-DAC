# Instruções para Agente de IA — Emanuel Franklyn
**Papel:** Engenheiro de Infraestrutura, Containerização (Docker Swarm) e Integrações Externas.

## Objetivo na Iteração I1
Garantir que todo o ecossistema suba via **Docker Swarm** (`docker stack deploy -c stack.yml`) com 3 serviços comunicando-se em rede interna, além de deixar estruturadas as interfaces/stubs para dependências externas (ASAAS API, Webhook e Java Mail) que serão ativadas nas iterações I2 e I3.

## Tarefas Obrigatórias (Iteração I1)
1. **Dockerfiles dos 3 Módulos**:
   - Criar `Dockerfile` otimizado (multi-stage build com Maven/Gradle + JRE) para o `charge-manager`.
   - Criar `Dockerfile` otimizado (multi-stage build com Maven/Gradle + JRE) para o `charge-proxy`.
   - Configurar o serviço `postgres` (usando imagem oficial `postgres:16-alpine` ou similar com variáveis de ambiente e volume persistente).
2. **Orquestração com Docker Swarm (`stack.yml`)**:
   - **PROIBIDO usar `docker-compose.yml`**. Criar exclusivamente `stack.yml` compatível com `docker stack deploy`.
   - Definir rede `overlay` interna (ex: `dac-network`) para que `charge-manager` encontre `charge-proxy` (via DNS interno, ex: `http://charge-proxy:8081/ws`) e `postgres` (`jdbc:postgresql://postgres:5432/chargedb`).
   - Expor apenas as portas necessárias para testes externos (ex: porta `8080` para a API REST do `charge-manager` e, opcionalmente, `8081` para inspeção do WSDL do `charge-proxy`).
   - Configurar `deploy.restart_policy`, `healthcheck` e ordenação lógica de inicialização (resiliência caso o banco demore alguns segundos a mais para aceitar conexões).
3. **Preparação das Dependências Externas (Deixar em Aberto/Stub para I2 e I3)**:
   - Configurar no `pom.xml` do `charge-proxy` a dependência do **Spring Cloud OpenFeign** e criar uma interface stub `AsaasFeignClient` (apontando para URL parametrizada via variável de ambiente `ASAAS_API_URL=https://sandbox.asaas.com/api/v3` e `ASAAS_API_KEY`), com métodos comentados/stubados para I2 (`criarCobrancaPix`) e I3 (`cancelarCobrancaPix`).
   - Criar estrutura de configuração de segurança para Webhook no `charge-proxy`: o valor configurado no ASAAS (`authToken`) será fornecido como `WEBHOOK_AUTH_TOKEN` e validado contra o header `asaas-access-token` recebido. Não usar Bearer nesse tráfego, pois o ASAAS não o envia; o motivo e a referência oficial estão no README.
   - Configurar no `pom.xml` do `charge-manager` a dependência **Java Mail (`spring-boot-starter-mail`)** e criar interface stub `EmailNotificationService` com implementação mock/log na I1, deixando o envio SMTP real em aberto para a I3.
4. **Documentação de Execução (`README.md`) e Git**:
   - Documentar no `README.md` raiz os comandos exatos para:
     1. Inicializar o Swarm (`docker swarm init`).
     2. Construir as imagens (`docker build ...`).
     3. Subir a stack (`docker stack deploy -c stack.yml dac-system`).
     4. Verificar status dos serviços (`docker stack services dac-system`).
     5. Executar o comando `curl` de teste da rota funcional da I1.

## Prompt Sugerido para o Agente de IA
> "Atue como um Engenheiro DevOps e Arquiteto Java. Preciso criar a infraestrutura Docker Swarm (`stack.yml`, sem usar docker-compose) e os `Dockerfiles` para um sistema Java Spring com 3 serviços: `charge-manager` (porta 8080), `charge-proxy` (porta 8081) e `postgres` (porta 5432). Além disso, configure os stubs e propriedades de ambiente (`.env.example` / variáveis no `stack.yml`) para as integrações externas que ficarão em aberto para as próximas iterações: OpenFeign para ASAAS Sandbox, autenticação do Webhook usando o header `asaas-access-token` e Java Mail no `charge-manager`. Gere também um `README.md` claro com os comandos de build, deploy no Swarm e teste via curl."

## Critérios de Aceite da I1
- `docker stack deploy -c stack.yml dac` sobe os 3 containers sem erros e todos atingem `1/1` replicas.
- O `charge-manager` consegue resolver o hostname `charge-proxy` e `postgres` dentro da rede Swarm.
- As integrações externas (ASAAS e SMTP) não quebram o boot da aplicação na I1 (estão isoladas por interfaces/stubs e variáveis de ambiente).

## Rodada final de integração (após as outras três entregas)

Depois que Emmanuel Florêncio, José Wilson e Maria Clara concluírem suas partes, o projeto retorna para Emanuel Franklyn. Ele fará o checkup integrado: build dos módulos, execução dos testes, deploy/validação no Docker Swarm e teste do fluxo I1 até a confirmação da persistência no PostgreSQL. Emanuel fará os ajustes finais de configuração e integração necessários e encaminhará problemas específicos de implementação ao responsável pelo módulo quando necessário.

Os demais integrantes devem concluir e documentar os critérios de aceite do próprio escopo, mas não precisam resolver incompatibilidades entre os módulos nem problemas de deploy que estejam fora da sua área. Isso não substitui os requisitos funcionais definidos para cada responsável; apenas centraliza a validação integrada e os ajustes de compatibilidade na rodada final.
