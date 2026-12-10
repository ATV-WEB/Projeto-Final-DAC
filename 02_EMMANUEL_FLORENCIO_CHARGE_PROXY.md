# Instruções para Agente de IA — Emmanuel Florêncio
**Papel:** Desenvolvedor Backend responsável pelo serviço **Charge Proxy** (Comunicação SOAP JAX-WS e Isolamento de Regras).

## Objetivo na Iteração I1
Implementar o microsserviço/módulo independente **Charge Proxy**, expondo um Web Service **SOAP (JAX-WS)** funcional que receba chamadas do `Charge Manager`, aplique uma regra/transformação de domínio do sistema (não regras do ASAAS) e retorne uma resposta válida para comprovar a comunicação entre serviços na I1.

## Tarefas Obrigatórias (Iteração I1)
1. **Estrutura Base do Projeto `charge-proxy`**:
   - Criar projeto Spring Boot / Spring Web Services configurado para rodar em Tomcat Apache (porta padrão `8081`).
   - Configurar suporte a **SOAP (JAX-WS)** (utilizando `spring-boot-starter-web-services` ou JAX-WS RI / Apache CXF compatível com Jakarta EE / Java 17+, garantindo geração e exposição automática do `.wsdl`).
2. **Contrato SOAP e Endpoint Funcional da I1**:
   - Definir o contrato SOAP (via XSD/WSDL ou anotações `@WebService` / `@Endpoint`) com um namespace próprio do sistema (ex: `http://dac.projeto.edu.br/proxy/ws`).
   - Implementar a operação de verificação/fluxo inicial da I1 (ex: `verificarDisponibilidadeProxy` ou `simularRegistroCobrancaI1`), que recebe um identificador/payload do `Charge Manager`, valida o formato conforme as regras do sistema e retorna um código de status interno do sistema (ex: `STATUS_SISTEMA: READY` ou protocolo interno gerado).
   - Garantir que o WSDL esteja acessível via HTTP GET (ex: `http://charge-proxy:8081/ws/chargeProxy.wsdl`) para que o cliente SOAP no `Charge Manager` consiga consumi-lo.
3. **Camada de Tradução de Regras (Domínio do Sistema)**:
   - Criar classes de domínio internas do Proxy (ex: `ProxyChargeRequest`, `ProxyChargeResponse`, `SystemChargeStatus` com enum `PENDING`, `REGISTERED`, `CANCELED`, `PAID`) garantindo que **nenhum modelo específico do ASAAS vaze para o Charge Manager**.
4. **Estrutura em Aberto (Iterações I2 e I3 — NÃO IMPLEMENTAR AGORA)**:
   - Deixar pacotes/classes esqueleto (`webhook` e `observer`) preparados para:
     - **I2**: Receber requisições HTTP POST de Webhook do ASAAS, validar o header `asaas-access-token` com o `authToken` configurado no ASAAS e delegar o processamento ao fluxo apropriado. O ASAAS não envia `Authorization: Bearer` nos Webhooks; a justificativa e a referência oficial estão no README.
     - **I3**: Notificar o `Charge Manager` sobre eventos recebidos utilizando o **padrão Observer** (ex: interface `ChargeEventObserver` / callback SOAP ou HTTP registrado).

## Prompt Sugerido para o Agente de IA
> "Atue como um Desenvolvedor Java especialista em Web Services SOAP (JAX-WS) e Spring Framework. Crie o projeto `charge-proxy` rodando na porta 8081 com Tomcat embutido. Exponha um serviço SOAP JAX-WS com WSDL acessível em `/ws/chargeProxy.wsdl` contendo uma operação funcional de teste para a Iteração I1 (`processarPingOuCobrancaTeste`) que recebe dados de uma cobrança de teste, valida regras internas do sistema e retorna um status padronizado do sistema (`REGISTERED` ou `PENDING`). Deixe pacotes estruturados com comentários `TODO: I2` e `TODO: I3` para a futura integração com ASAAS, Webhook e padrão Observer."

## Critérios de Aceite da I1
- O serviço `charge-proxy` inicia sem erros na porta `8081`.
- O WSDL é exibido corretamente ao acessar a URL do serviço SOAP.
- A chamada SOAP disparada pelo `Charge Manager` é processada com sucesso e retorna a resposta XML esperada.

## Handoff e integração final

Entregue o Proxy conforme estes critérios e documente o endereço do WSDL, operações, exemplos de request/response e configurações necessárias. Após as entregas de José Wilson e Maria Clara, Emanuel Franklyn fará a rodada final de build, testes, execução via Docker Swarm e validação ponta a ponta, incluindo os ajustes de integração necessários.

O responsável pelo Proxy não precisa corrigir incompatibilidades em módulos alheios ao seu escopo. Basta deixar o contrato SOAP e o serviço do Proxy funcionais e claros para o Manager; questões de integração entre módulos serão tratadas no checkup final, com retorno ao responsável apropriado se houver uma correção local necessária.
