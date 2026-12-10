# Projeto Final DAC

Estrutura inicial do sistema de cobranças PIX, com `charge-manager`, `charge-proxy` e PostgreSQL. O repositório usa Maven multi-módulo e Docker Swarm (`stack.yml`). Integrações externas ASAAS, webhook e SMTP permanecem como configuração/stub para iterações futuras.

## Requisitos

- Java 17+ e Maven 3.9+ para execução local.
- Docker com suporte a Swarm para deploy.

## Build das imagens

Na raiz do repositório:

```bash
mvn -B clean verify
docker build -f charge-manager/Dockerfile -t charge-manager:local .
docker build -f charge-proxy/Dockerfile -t charge-proxy:local .
```

`mvn clean verify` executa os testes automatizados dos dois módulos. Cada Dockerfile também executa `mvn verify` antes de montar sua imagem. Para rodar somente os testes: `mvn test`.

A suíte cobre validação da rota e mapeamento de erro SOAP, ordem da orquestração
REST/SOAP/JDBC, tratamento de `commit`/`rollback`, regras internas do Proxy e a
publicação do WSDL com uma chamada SOAP HTTP real. Há um teste ponta a ponta que
inicia Manager e Proxy reais e confirma o fluxo REST → SOAP → JDBC no PostgreSQL 16
via Testcontainers. Outro teste do Manager valida migration, gravação e consulta
isolando o Proxy. Os testes com Testcontainers são ignorados automaticamente se
Docker não estiver disponível; para executar toda a cobertura de integração, rode
`mvn verify` em uma máquina com Docker.

Construa as imagens no nó que executará a stack. Em um cluster Swarm com múltiplos nós, publique as imagens em um registry e substitua as referências `:local` do `stack.yml` pelas imagens publicadas. O Swarm não distribui imagens locais entre nós.

## Deploy Swarm

O comando `docker stack deploy` não carrega `.env` automaticamente. Para usar os valores do exemplo no shell Bash:

```bash
cp .env.example .env
set -a
. ./.env
set +a
docker swarm init
docker build -f charge-manager/Dockerfile -t charge-manager:local .
docker build -f charge-proxy/Dockerfile -t charge-proxy:local .
docker stack deploy -c stack.yml dac-system
docker stack services dac-system
```

O PostgreSQL tem volume persistente e healthcheck. Serviços reiniciam em caso de falha; o Swarm não oferece ordenação de inicialização para `depends_on`, então aplicações devem tolerar indisponibilidade temporária do banco.

### Autenticação do Webhook ASAAS (I2)

O enunciado do projeto descreve a segurança do Webhook como `Authentication: Bearer <token>`. Para a integração real, adotaremos o contrato enviado pelo ASAAS: ele **não** envia autenticação Bearer nem Basic Auth. O token configurado no campo `authToken` do Webhook é enviado no header `asaas-access-token`; o Proxy deve comparar esse valor com `WEBHOOK_AUTH_TOKEN`. Esse segredo é próprio do Webhook e não deve ser a API key do ASAAS.

Essa adaptação é necessária para que o endpoint aceite as notificações reais do provedor, em vez de esperar um header que o ASAAS não envia. A FAQ oficial documenta isso na seção [“Does Asaas send a Bearer Token in Webhooks?”](https://docs.asaas.com/docs/webhooks-faq#does-asaas-send-a-bearer-token-in-webhooks).

## Acesso e smoke test

Valide a sintaxe e a configuração interpolada do Swarm antes do deploy:

```bash
docker stack config -c stack.yml
```

- Manager: `http://localhost:8080` (ou porta definida em `MANAGER_PORT`).
- Proxy: `http://localhost:8081` (ou porta definida em `PROXY_PORT`).
- PostgreSQL: disponível internamente como `postgres:5432` na overlay `dac-network`.

A rota REST ponta a ponta da I1 está disponível em `POST /api/v1/cobrancas/teste-i1`. Ela chama o Proxy via SOAP, persiste cliente e cobrança com JDBC no PostgreSQL e consulta a cobrança gravada. Execute o smoke test depois que os três serviços estiverem saudáveis:

```bash
curl -i -X POST http://localhost:8080/api/v1/cobrancas/teste-i1 \
  -H 'Content-Type: application/json' \
  -d '{"nome":"Maria Silva","email":"maria@example.com","cpf":"12345678901","valor":25.90,"descricao":"Teste integrado I1"}'
```

Uma resposta `201 Created` inclui os identificadores do cliente e da cobrança, o status e protocolo retornados pelo Proxy e a confirmação da persistência.

## Encerrar e limpar

```bash
docker stack rm dac-system
```

Para apagar também os dados persistidos, remova explicitamente o volume `dac-system_postgres_data` após a stack ser removida.

## Charge Proxy — contrato SOAP I1

O serviço escuta na porta `8081` e usa JAX-WS com Apache CXF. O WSDL é gerado a partir do contrato JAX-WS e publicado em:

```text
http://charge-proxy:8081/services/chargeProxy?wsdl
```

Em execução local, use `http://localhost:8081/services/chargeProxy?wsdl`. A operação JAX-WS é `simularRegistroCobrancaI1`, no namespace `http://dac.projeto.edu.br/proxy/ws`. Ela valida o identificador, o valor positivo com até duas casas decimais e uma descrição de 1 a 200 caracteres. Quando válido, devolve estado interno `REGISTERED` e um protocolo determinístico para a requisição. Não chama o ASAAS.

Exemplo de corpo SOAP 1.1:

```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                  xmlns:proxy="http://dac.projeto.edu.br/proxy/ws">
  <soapenv:Header/>
  <soapenv:Body>
    <proxy:simularRegistroCobrancaI1Request>
      <proxy:requestId>smoke-001</proxy:requestId>
      <proxy:amount>25.90</proxy:amount>
      <proxy:description>Teste I1</proxy:description>
    </proxy:simularRegistroCobrancaI1Request>
  </soapenv:Body>
</soapenv:Envelope>
```

Resposta esperada (o protocolo depende dos dados enviados):

```xml
<simularRegistroCobrancaI1Response xmlns="http://dac.projeto.edu.br/proxy/ws">
  <requestId>smoke-001</requestId>
  <status>REGISTERED</status>
  <protocol>...</protocol>
</simularRegistroCobrancaI1Response>
```

Envie o envelope para `POST /services/chargeProxy` com `Content-Type: text/xml; charset=utf-8` e `SOAPAction: ""`. Requisições inválidas resultam em SOAP Fault. Não é necessário configurar credenciais do ASAAS ou SMTP para I1. Webhook permanece `TODO: I2`; Observer permanece `TODO: I3`.

## Charge Manager — API REST I1

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- Endpoint: `POST /api/v1/cobrancas/teste-i1`
- O manager valida o payload, chama o Charge Proxy por SOAP e grava e consulta o cliente e a cobrança no PostgreSQL via JDBC.

Exemplo:

```bash
curl -i -X POST http://localhost:8080/api/v1/cobrancas/teste-i1 \
  -H 'Content-Type: application/json' \
  -d '{"nome":"Maria Silva","email":"maria@example.com","cpf":"12345678901","valor":25.90,"descricao":"Teste integrado I1"}'
```

Em sucesso, responde `201 Created` com `clienteId`, dados da cobrança consultada após a gravação, `statusProxy`, `protocoloProxy` e `persistencia: CONFIRMADA`. Payload inválido responde `400`; falha SOAP responde `502`.
