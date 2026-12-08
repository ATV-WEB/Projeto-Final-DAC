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

Em um cluster Swarm com múltiplos nós, publique as imagens em um registry e substitua as referências `:local` do `stack.yml` pelas imagens publicadas.

## Deploy Swarm

O comando `docker stack deploy` não carrega `.env` automaticamente. Para usar os valores do exemplo no shell Bash:

```bash
cp .env.example .env
set -a
. ./.env
set +a
docker swarm init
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

A rota REST ponta a ponta ainda será implementada pela equipe responsável pelas camadas `api` e `business`. Depois que ela for adicionada, valide com o comando definido no contrato da rota, por exemplo:

```bash
curl -i -X POST http://localhost:8080/api/v1/cobrancas/teste-i1 \
  -H 'Content-Type: application/json' \
  -d '{}'
```

## Encerrar e limpar

```bash
docker stack rm dac-system
```

Para apagar também os dados persistidos, remova explicitamente o volume `dac-system_postgres_data` após a stack ser removida.
