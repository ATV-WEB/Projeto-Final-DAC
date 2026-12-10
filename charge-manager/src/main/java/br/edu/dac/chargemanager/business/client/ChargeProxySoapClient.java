package br.edu.dac.chargemanager.business.client;

import jakarta.xml.ws.Service;
import jakarta.xml.ws.soap.SOAPBinding;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.xml.namespace.QName;
import java.math.BigDecimal;

@Component
public class ChargeProxySoapClient {
    private static final String NS = "http://dac.projeto.edu.br/proxy/ws";
    private static final QName SERVICE_NAME = new QName(NS, "ChargeProxy");
    private static final QName PORT_NAME = new QName(NS, "ChargeProxyPort");

    private final ChargeProxyPort port;

    public ChargeProxySoapClient(@Value("${charge.proxy.url:http://charge-proxy:8081}") String baseUrl) {
        var endpoint = baseUrl.replaceAll("/+$", "") + "/services/chargeProxy";
        var service = Service.create(SERVICE_NAME);
        service.addPort(PORT_NAME, SOAPBinding.SOAP11HTTP_BINDING, endpoint);
        this.port = service.getPort(PORT_NAME, ChargeProxyPort.class);
    }

    public ProxyResult simularRegistro(String requestId, BigDecimal amount, String description) {
        var response = port.simularRegistroCobrancaI1(
                new SimularRegistroCobrancaI1Request(requestId, amount, description));
        return new ProxyResult(response.getStatus(), response.getProtocol());
    }

    public record ProxyResult(String status, String protocol) { }
}
