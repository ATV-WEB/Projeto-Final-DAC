package br.edu.dac.chargemanager.business.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.ws.client.core.WebServiceTemplate;
import org.springframework.xml.transform.StringSource;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import javax.xml.transform.dom.DOMResult;

@Component
public class ChargeProxySoapClient {
    private static final String NS = "http://dac.projeto.edu.br/proxy/ws";
    private final WebServiceTemplate template = new WebServiceTemplate();
    private final String endpoint;

    public ChargeProxySoapClient(@Value("${charge.proxy.url:http://charge-proxy:8081}") String baseUrl) {
        this.endpoint = baseUrl.replaceAll("/+$", "") + "/ws";
    }

    public ProxyResult simularRegistro(String requestId, java.math.BigDecimal amount, String description) {
        var requestXml = """
                <proxy:simularRegistroCobrancaI1Request xmlns:proxy="%s">
                  <proxy:requestId>%s</proxy:requestId><proxy:amount>%s</proxy:amount><proxy:description>%s</proxy:description>
                </proxy:simularRegistroCobrancaI1Request>
                """.formatted(NS, escape(requestId), amount.toPlainString(), escape(description));
        var result = new DOMResult();
        template.sendSourceAndReceiveToResult(endpoint, new StringSource(requestXml), result);
        var document = (Document) result.getNode();
        return new ProxyResult(value(document, "status"), value(document, "protocol"));
    }

    private static String value(Document document, String localName) {
        var nodes = document.getElementsByTagNameNS(NS, localName);
        if (nodes.getLength() == 0) throw new IllegalStateException("Resposta SOAP sem o campo " + localName);
        return nodes.item(0).getTextContent();
    }

    private static String escape(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&apos;");
    }

    public record ProxyResult(String status, String protocol) { }
}
