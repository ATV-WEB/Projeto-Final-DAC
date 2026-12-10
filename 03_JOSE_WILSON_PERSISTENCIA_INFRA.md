# Instruções para Agente de IA — José Wilson
**Papel:** Desenvolvedor Backend responsável pela camada **`infra` (Persistência JDBC, Transações Explícitas e Banco PostgreSQL)** do **Charge Manager**.

## Objetivo na Iteração I1
Implementar toda a camada de persistência (`infra`) do `Charge Manager` utilizando **JDBC puro**, controle explícito de transações (`commit` e `rollback`), banco **PostgreSQL** e versionamento de esquema com **Flyway** (ou `schema.sql`), suportando a rota ponta-a-ponta da I1.

## Tarefas Obrigatórias (Iteração I1)
1. **Modelagem e Versionamento do Banco de Dados (Flyway ou `schema.sql`)**:
   - Criar script de migração inicial (`src/main/resources/db/migration/V1__create_initial_tables.sql` para Flyway, ou `schema.sql`).
   - Modelar as tabelas essenciais já pensando na evolução do sistema, mas funcionais para a I1:
     - `clientes` (`id`, `nome`, `email`, `cpf`, `criado_em`)
     - `cobrancas` (`id`, `cliente_id`, `valor`, `status`, `codigo_pix`, `txid_externo`, `criado_em`, `atualizado_em`)
     - `health_audit` ou registro real na tabela `cobrancas`/`clientes` para validar a rota ponta-a-ponta da I1.
2. **Gerenciamento de Conexão JDBC (Requisito `m1` e `m7`)**:
   - **PROIBIDO usar JPA, Hibernate ou Spring Data JDBC**. Utilizar exclusivamente `javax.sql.DataSource` / `java.sql.Connection`, `PreparedStatement` e `ResultSet`.
   - Criar uma fábrica/gerenciador de conexões (`ConnectionManager` ou `TransactionManager`) na camada `infra` do `Charge Manager`.
3. **Controle Explícito de Transações (Requisito `m2`)**:
   - Implementar mecanismo explícito onde toda operação de escrita execute `connection.setAutoCommit(false)`.
   - Em caso de sucesso: executar `connection.commit()`.
   - Em caso de qualquer exceção (`SQLException` ou `RuntimeException`): executar `connection.rollback()` e relançar exceção de infraestrutura tratada.
   - Garantir o fechamento adequado de `ResultSet`, `PreparedStatement` e `Connection` (usando `try-with-resources`).
4. **Repositórios/DAOs JDBC para a Iteração I1**:
   - Implementar `CobrancaJdbcRepository` (e `ClienteJdbcRepository` base) dentro do pacote `br.edu.dac.chargemanager.infra.repository`.
   - Implementar método de inserção e consulta (ex: `salvarRegistroTesteI1` e `buscarPorId` / `listarTodos`) que será invocado pela camada `business` durante o teste ponta-a-ponta da I1.
5. **Escopo em Aberto (Iterações I2 e I3 — NÃO IMPLEMENTAR AGORA)**:
   - Deixar assinaturas de métodos preparadas (com `TODO: I3`) para atualização de status (`atualizarStatus(UUID id, StatusCobranca status)`) e consultas por identificador externo do ASAAS.

## Prompt Sugerido para o Agente de IA
> "Atue como um Engenheiro de Software Java especialista em bancos de dados relacionais e JDBC puro. Implemente a camada `infra` do projeto Spring Boot `charge-manager` conectando ao PostgreSQL. Use Flyway (`V1__init.sql`) para criar as tabelas `clientes` e `cobrancas`. Crie um gerenciador de transações JDBC explícito que desativa o `autoCommit`, realiza `commit()` em caso de sucesso e `rollback()` em caso de falha, sem usar JPA ou Hibernate. Implemente um `CobrancaJdbcRepository` com métodos de inserção e busca para validar a rota funcional da Iteração I1."

## Critérios de Aceite da I1
- As tabelas são criadas automaticamente no PostgreSQL ao subir o container do `charge-manager`.
- A rota funcional da I1 grava e lê um registro real no PostgreSQL utilizando JDBC puro.
- O código evidencia explicitamente `setAutoCommit(false)`, `commit()` e `rollback()`.

## Handoff e integração final

Entregue o esquema, as operações JDBC/DAOs e seus contratos para uso pela camada `business`, registrando quais campos e métodos são necessários para a rota I1. Depois das entregas de Emmanuel Florêncio e Maria Clara, Emanuel Franklyn executará a validação final dos builds, testes, Docker Swarm e fluxo integrado até o PostgreSQL, e fará os ajustes de integração necessários.

José deve atender aos critérios de persistência do seu escopo, mas não precisa resolver falhas de SOAP, API ou deploy em outros módulos. Problemas de compatibilidade entre componentes serão tratados no checkup final, com retorno ao responsável quando a correção pertencer à camada JDBC.
