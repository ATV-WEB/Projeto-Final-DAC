package br.edu.dac.chargemanager;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.boot.web.context.WebServerApplicationContext;

import java.net.URLClassLoader;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** Exercises the real Manager REST endpoint, Proxy JAX-WS endpoint, and PostgreSQL together. */
@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class FluxoI1EndToEndIntegrationTest {
    static {
        // Testcontainers' bundled docker-java otherwise negotiates the legacy 1.32 API.
        System.setProperty("api.version", System.getProperty("api.version", "1.40"));
    }

    @Container
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("chargedb").withUsername("chargedb").withPassword("chargedb");

    private static ConfigurableApplicationContext proxyContext;
    private static URLClassLoader proxyClassLoader;

    @Autowired TestRestTemplate http;
    @Autowired JdbcTemplate jdbc;

    @BeforeAll
    static void startProxy() throws Exception {
        var proxyClasses = Path.of("..", "charge-proxy", "target", "classes").toAbsolutePath();
        assertTrue(proxyClasses.toFile().isDirectory(), "Charge Proxy must be compiled before Manager tests");
        proxyClassLoader = new URLClassLoader(new java.net.URL[]{proxyClasses.toUri().toURL()},
                Thread.currentThread().getContextClassLoader());
        var previousClassLoader = Thread.currentThread().getContextClassLoader();
        try {
            Thread.currentThread().setContextClassLoader(proxyClassLoader);
            var proxyApplication = Class.forName("br.edu.dac.chargeproxy.ChargeProxyApplication", true,
                    proxyClassLoader);
            proxyContext = new SpringApplicationBuilder(proxyApplication)
                    .run("--spring.config.location=classpath:/proxy-integration.yml",
                            "--server.port=0", "--spring.main.banner-mode=off");
        } finally {
            Thread.currentThread().setContextClassLoader(previousClassLoader);
        }
    }

    @DynamicPropertySource
    static void configureIntegrationServices(DynamicPropertyRegistry properties) {
        int proxyPort = ((WebServerApplicationContext) proxyContext).getWebServer().getPort();

        properties.add("DB_URL", postgres::getJdbcUrl);
        properties.add("DB_USERNAME", postgres::getUsername);
        properties.add("DB_PASSWORD", postgres::getPassword);
        properties.add("CHARGE_PROXY_URL", () -> "http://127.0.0.1:" + proxyPort);
        properties.add("spring.datasource.url", postgres::getJdbcUrl);
        properties.add("spring.datasource.username", postgres::getUsername);
        properties.add("spring.datasource.password", postgres::getPassword);
        properties.add("charge.proxy.url", () -> "http://127.0.0.1:" + proxyPort);
    }

    @AfterAll
    static void stopProxy() {
        if (proxyContext != null) proxyContext.close();
        if (proxyClassLoader != null) {
            try {
                proxyClassLoader.close();
            } catch (Exception exception) {
                throw new IllegalStateException("Could not close Charge Proxy test classloader", exception);
            }
        }
    }

    @Test
    void completesRestSoapAndJdbcFlowAgainstRealServicesAndPostgres() {
        var request = Map.of(
                "nome", "Teste End-to-End I1",
                "email", "i1-e2e@example.test",
                "cpf", "98765432109",
                "valor", 31.75,
                "descricao", "Fluxo REST SOAP JDBC PostgreSQL");

        var response = http.postForEntity("/api/v1/cobrancas/teste-i1", request, Map.class);

        assertEquals(HttpStatus.CREATED, response.getStatusCode(), String.valueOf(response.getBody()));
        assertNotNull(response.getBody());
        assertEquals("REGISTERED", response.getBody().get("statusProxy"));
        assertNotNull(response.getBody().get("protocoloProxy"));
        assertEquals("CONFIRMADA", response.getBody().get("persistencia"));

        String clientId = response.getBody().get("clienteId").toString();
        String chargeId = response.getBody().get("cobrancaId").toString();
        assertEquals(1, jdbc.queryForObject(
                "SELECT count(*) FROM clientes WHERE id = ?::uuid AND cpf = ?",
                Integer.class, clientId, "98765432109"));
        assertEquals(1, jdbc.queryForObject(
                "SELECT count(*) FROM cobrancas WHERE id = ?::uuid AND cliente_id = ?::uuid " +
                        "AND status = 'REGISTERED' AND valor = 31.75",
                Integer.class, chargeId, clientId));
    }
}
