package br.edu.dac.chargemanager.business.client;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

import java.math.BigDecimal;

@XmlRootElement(name = "simularRegistroCobrancaI1Request", namespace = ChargeProxyPort.NAMESPACE)
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "SimularRegistroCobrancaI1Request", namespace = ChargeProxyPort.NAMESPACE,
        propOrder = {"requestId", "amount", "description"})
public class SimularRegistroCobrancaI1Request {
    @XmlElement(namespace = ChargeProxyPort.NAMESPACE, required = true)
    private String requestId;
    @XmlElement(namespace = ChargeProxyPort.NAMESPACE, required = true)
    private BigDecimal amount;
    @XmlElement(namespace = ChargeProxyPort.NAMESPACE, required = true)
    private String description;

    public SimularRegistroCobrancaI1Request() { }

    public SimularRegistroCobrancaI1Request(String requestId, BigDecimal amount, String description) {
        this.requestId = requestId;
        this.amount = amount;
        this.description = description;
    }

    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
