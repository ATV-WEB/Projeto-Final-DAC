package br.edu.dac.chargemanager.business.client;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlRootElement(name = "simularRegistroCobrancaI1Response", namespace = ChargeProxyPort.NAMESPACE)
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "SimularRegistroCobrancaI1Response", namespace = ChargeProxyPort.NAMESPACE,
        propOrder = {"requestId", "status", "protocol"})
public class SimularRegistroCobrancaI1Response {
    @XmlElement(namespace = ChargeProxyPort.NAMESPACE, required = true)
    private String requestId;
    @XmlElement(namespace = ChargeProxyPort.NAMESPACE, required = true)
    private String status;
    @XmlElement(namespace = ChargeProxyPort.NAMESPACE, required = true)
    private String protocol;

    public SimularRegistroCobrancaI1Response() { }

    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getProtocol() { return protocol; }
    public void setProtocol(String protocol) { this.protocol = protocol; }
}
