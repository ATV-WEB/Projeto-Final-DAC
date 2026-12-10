package br.edu.dac.chargeproxy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = ChargeProxySoapIntegrationTest.TestApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ChargeProxySoapIntegrationTest {
    @Autowired TestRestTemplate http;

    @Test
    void publishesWsdlAndProcessesSoapRegistrationRequest() {
        var wsdl = http.getForEntity("/services/chargeProxy?wsdl", String.class);
        assertTrue(wsdl.getStatusCode().is2xxSuccessful(), wsdl.getStatusCode() + " " + wsdl.getBody());
        assertNotNull(wsdl.getBody());
        assertTrue(wsdl.getBody().contains("simularRegistroCobrancaI1Request"));
        assertTrue(wsdl.getBody().contains("ChargeProxyPort"));

        var headers = new HttpHeaders();
        headers.setContentType(MediaType.TEXT_XML);
        headers.set("SOAPAction", "\"\"");
        var envelope = """
                <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                                  xmlns:proxy="http://dac.projeto.edu.br/proxy/ws">
                  <soapenv:Header/><soapenv:Body>
                    <proxy:simularRegistroCobrancaI1Request>
                      <proxy:requestId>smoke-001</proxy:requestId>
                      <proxy:amount>25.90</proxy:amount>
                      <proxy:description>Teste SOAP I1</proxy:description>
                    </proxy:simularRegistroCobrancaI1Request>
                  </soapenv:Body>
                </soapenv:Envelope>
                """;

        var response = http.postForEntity("/services/chargeProxy", new HttpEntity<>(envelope, headers), String.class);

        assertTrue(response.getStatusCode().is2xxSuccessful());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().contains("REGISTERED"), response.getBody());
        assertTrue(response.getBody().contains("smoke-001"));
        assertTrue(response.getBody().contains("protocol"));
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @Import({JaxWsConfiguration.class,
            br.edu.dac.chargeproxy.api.ChargeProxyEndpoint.class,
            br.edu.dac.chargeproxy.business.ChargeProxyService.class})
    static class TestApplication { }
}
