package br.edu.dac.chargemanager.business.client;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class ChargeProxySoapClientTest {
    private HttpServer server;
    private AtomicReference<String> requestBody;
    private ChargeProxySoapClient client;

    @BeforeEach
    void startSoapStub() throws Exception {
        requestBody = new AtomicReference<>();
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/services/chargeProxy", exchange -> {
            requestBody.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            var response = """
                    <soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/"
                                   xmlns:proxy="http://dac.projeto.edu.br/proxy/ws">
                      <soap:Body><proxy:simularRegistroCobrancaI1Response>
                        <proxy:requestId>smoke-001</proxy:requestId>
                        <proxy:status>REGISTERED</proxy:status>
                        <proxy:protocol>protocol-1</proxy:protocol>
                      </proxy:simularRegistroCobrancaI1Response></soap:Body>
                    </soap:Envelope>
                    """.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "text/xml; charset=utf-8");
            exchange.sendResponseHeaders(200, response.length);
            try (var output = exchange.getResponseBody()) { output.write(response); }
        });
        server.start();
        client = new ChargeProxySoapClient("http://127.0.0.1:" + server.getAddress().getPort());
    }

    @AfterEach
    void stopSoapStub() { server.stop(0); }

    @Test
    void sendsSoapRequestAndReadsProxyResponse() {
        var response = client.simularRegistro("smoke-001", new BigDecimal("25.90"), "Teste I1");

        assertEquals("REGISTERED", response.status());
        assertEquals("protocol-1", response.protocol());
        assertNotNull(requestBody.get());
        assertTrue(requestBody.get().contains("simularRegistroCobrancaI1Request"));
        assertTrue(requestBody.get().contains("smoke-001"));
        assertTrue(requestBody.get().contains("25.90"));
        assertTrue(requestBody.get().contains("Teste I1"));
    }
}
