# Instruções para Agente de IA — Maria Clara
**Papel:** Desenvolvedora Backend responsável pelas camadas **`api` e `business`** do **Charge Manager** e integração como **Cliente SOAP (JAX-WS)**.

## Objetivo na Iteração I1
Estruturar o projeto `charge-manager` seguindo rigorosamente a **arquitetura em 3 camadas (`api`, `business`, `infra`)**, implementar o **Cliente SOAP (JAX-WS)** que consome o `Charge Proxy` e expor uma **rota REST funcional** que atravesse todas as camadas (`api` -> `business` -> `Charge Proxy (SOAP)` -> `business` -> `infra (JDBC/PostgreSQL)`).

## Tarefas Obrigatórias (Iteração I1)
1. **Arquitetura em 3 Camadas Estrita (Requisito `m3`)**:
   - Organizar o projeto `charge-manager` nos pacotes bem definidos:
     - `br.edu.dac.chargemanager.api` (Controllers REST, DTOs de Request/Response, Exception Handlers).
     - `br.edu.dac.chargemanager.business` (Serviços de negócio, Entidades de domínio, Regras de validação, Cliente SOAP para o Proxy).
     - `br.edu.dac.chargemanager.infra` (Camada desenvolvida por José Wilson — persistência JDBC).
   - Garantir que `api` **nunca** acesse `infra` diretamente (toda chamada passa obrigatoriamente por `business`).
2. **Cliente SOAP (JAX-WS) para o Charge Proxy**:
   - Implementar dentro de `business` (ou subpacote `business.client`) o cliente SOAP (usando `WebServiceTemplate` ou stub JAX-WS gerado a partir do contrato do `Charge Proxy`).
   - Configurar a URL do `Charge Proxy` via propriedade (`charge.proxy.url=${CHARGE_PROXY_URL:http://charge-proxy:8081/ws}`).
3. **Rota Funcional Ponta-a-Ponta da Iteração I1**:
   - Criar um endpoint REST na camada `api` (ex: `POST /api/v1/health-flow` ou `POST /api/v1/cobrancas/teste-i1`) que execute o seguinte fluxo completo:
     1. **Camada `api`**: Recebe payload JSON simples (ex: nome, valor ou mensagem de teste) e valida entrada.
     2. **Camada `business`**: Invoca o `Charge Proxy` via **SOAP** para validar/registrar a comunicação entre serviços.
     3. **Camada `business` -> `infra`**: Com a resposta positiva do Proxy, chama o repositório JDBC (de José Wilson) para persistir o registro transacional no **PostgreSQL** e consulta o registro salvo.
     4. **Camada `api`**: Retorna HTTP `200 OK` (ou `201 Created`) com um JSON comprovando: status do banco de dados, resposta recebida do Charge Proxy via SOAP e dados persistidos.
4. **Escopo em Aberto (Iterações I2 e I3 — NÃO IMPLEMENTAR AGORA)**:
   - Deixar endpoints/serviços esqueleto (retornando `501 Not Implemented` ou marcados com `TODO: I3`) para:
     - Cadastro completo de clientes (`f1`).
     - Criação real de cobrança PIX (`f2`, `f3`), cancelamento (`m5`), atualização de status (`PENDING`, `REGISTERED`, `CANCELED`, `PAID` - `f4`) e disparo de e-mail (`f5`).
     - Endpoint/Receptor do padrão Observer (`m8`) para receber notificações do `Charge Proxy`.

## Prompt Sugerido para o Agente de IA
> "Atue como uma Arquiteta de Software Java e Desenvolvedora Spring Framework. Estruture o projeto `charge-manager` em 3 camadas estritas (`api`, `business`, `infra`). Na camada `api`, crie um Controller REST (`POST /api/v1/cobrancas/teste-i1`). Na camada `business`, implemente um serviço que chama o microsserviço `charge-proxy` via SOAP (JAX-WS) usando URL configurável por variável de ambiente, e em seguida chama a camada `infra` (JDBC) para salvar e retornar um registro do PostgreSQL. Deixe os endpoints finais de cadastro de cliente, cobrança PIX e callback Observer estruturados com `TODO: I3` para as próximas iterações."

## Critérios de Aceite da I1
- Separação clara entre pacotes `api`, `business` e `infra` (sem acoplamento indevido).
- Uma única requisição HTTP na rota da I1 passa pela camada `api`, executa lógica na `business`, comunica-se via SOAP com o `Charge Proxy`, persiste no PostgreSQL via `infra` e retorna sucesso ao cliente.

## Handoff e integração final

Como a rota de Maria consome tanto o contrato SOAP do Proxy quanto os repositórios JDBC, esta etapa vem depois das entregas de Emmanuel Florêncio e José Wilson. Entregue a rota I1 conforme os critérios acima e documente o payload, resposta, URL e variáveis necessárias.

Após as três entregas, Emanuel Franklyn fará o checkup final com build, testes, execução via Docker Swarm e chamada real do fluxo ponta a ponta, aplicando os ajustes de integração necessários. Maria não precisa corrigir problemas internos do Proxy ou da persistência fora do seu escopo; incompatibilidades serão direcionadas ao responsável apropriado nessa rodada. A orquestração `api` → `business` continua sendo parte da entrega de Maria.
