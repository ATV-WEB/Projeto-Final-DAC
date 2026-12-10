package br.edu.dac.chargemanager;

import br.edu.dac.chargemanager.business.client.ChargeProxySoapClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class FluxoI1PostgresIntegrationTest {
    static {
        // Testcontainers' bundled docker-java otherwise negotiates the legacy 1.32 API.
        System.setProperty("api.version", System.getProperty("api.version", "1.40"));
    }

    @Container
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("chargedb").withUsername("chargedb").withPassword("chargedb");

    @DynamicPropertySource
    static void configureDatabase(DynamicPropertyRegistry properties) {
        properties.add("spring.datasource.url", postgres::getJdbcUrl);
        properties.add("spring.datasource.username", postgres::getUsername);
        properties.add("spring.datasource.password", postgres::getPassword);
        properties.add("charge.proxy.url", () -> "http://127.0.0.1:1");
    }

    @Autowired TestRestTemplate http;
    @Autowired JdbcTemplate jdbc;
    @MockBean ChargeProxySoapClient proxy;

    @Test
    void appliesMigrationAndExecutesRestToJdbcFlowAgainstPostgres() {
        when(proxy.simularRegistro(anyString(), any(), eq("Teste I1")))
                .thenReturn(new ChargeProxySoapClient.ProxyResult("REGISTERED", "protocol-db-1"));
        var request = Map.of("nome", "Ana Silva", "email", "ana@example.test",
                "cpf", "12345678901", "valor", 25.90, "descricao", "Teste I1");

        var response = http.postForEntity("/api/v1/cobrancas/teste-i1", request, Map.class);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("REGISTERED", response.getBody().get("statusProxy"));
        assertEquals("protocol-db-1", response.getBody().get("protocoloProxy"));
        assertEquals("CONFIRMADA", response.getBody().get("persistencia"));
        var customerId = response.getBody().get("clienteId").toString();
        var chargeId = response.getBody().get("cobrancaId").toString();
        assertEquals(1, jdbc.queryForObject("SELECT count(*) FROM clientes WHERE id = ?::uuid", Integer.class, customerId));
        assertEquals(1, jdbc.queryForObject("SELECT count(*) FROM cobrancas WHERE id = ?::uuid AND cliente_id = ?::uuid AND status = 'REGISTERED' AND valor = 25.90", Integer.class, chargeId, customerId));
    }
}
