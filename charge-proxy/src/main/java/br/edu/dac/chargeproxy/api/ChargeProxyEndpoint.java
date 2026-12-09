package br.edu.dac.chargeproxy.api;

import br.edu.dac.chargeproxy.SoapWebServiceConfiguration;
import br.edu.dac.chargeproxy.business.ChargeProxyService;
import br.edu.dac.chargeproxy.domain.ProxyChargeRequest;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;
import org.springframework.ws.soap.server.endpoint.annotation.SoapFault;
import org.springframework.ws.soap.server.endpoint.annotation.FaultCode;

import java.math.BigDecimal;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;

@Endpoint
public class ChargeProxyEndpoint {
    private final ChargeProxyService service;

    public ChargeProxyEndpoint(ChargeProxyService service) { this.service = service; }

    @PayloadRoot(namespace = SoapWebServiceConfiguration.NAMESPACE_URI, localPart = "simularRegistroCobrancaI1Request")
    @ResponsePayload
    public SimularRegistroCobrancaI1Response simularRegistroCobrancaI1(@RequestPayload SimularRegistroCobrancaI1Request request) {
        try {
            var result = service.simulateRegistration(new ProxyChargeRequest(
                    request.getRequestId(), request.getAmount(), request.getDescription()));
            var response = new SimularRegistroCobrancaI1Response();
            response.setRequestId(result.requestId());
            response.setStatus(result.status().name());
            response.setProtocol(result.protocol());
            return response;
        } catch (IllegalArgumentException ex) {
            throw new InvalidChargeRequestException(ex.getMessage());
        }
    }

    @SoapFault(faultCode = FaultCode.CLIENT)
    public static class InvalidChargeRequestException extends RuntimeException {
        public InvalidChargeRequestException(String message) { super(message); }
    }

    @XmlRootElement(name = "simularRegistroCobrancaI1Request", namespace = SoapWebServiceConfiguration.NAMESPACE_URI)
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class SimularRegistroCobrancaI1Request {
        private String requestId;
        private BigDecimal amount;
        private String description;
        public String getRequestId() { return requestId; }
        public void setRequestId(String requestId) { this.requestId = requestId; }
        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }

    @XmlRootElement(name = "simularRegistroCobrancaI1Response", namespace = SoapWebServiceConfiguration.NAMESPACE_URI)
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class SimularRegistroCobrancaI1Response {
        private String requestId;
        private String status;
        private String protocol;
        public String getRequestId() { return requestId; }
        public void setRequestId(String requestId) { this.requestId = requestId; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public String getProtocol() { return protocol; }
        public void setProtocol(String protocol) { this.protocol = protocol; }
    }
}
