package br.edu.dac.chargeproxy.api;

import br.edu.dac.chargeproxy.business.ChargeProxyService;
import br.edu.dac.chargeproxy.domain.ProxyChargeRequest;
import jakarta.jws.WebService;
import org.springframework.stereotype.Component;

@Component
@WebService(endpointInterface = "br.edu.dac.chargeproxy.api.ChargeProxyPort",
        serviceName = "ChargeProxy", portName = "ChargeProxyPort",
        targetNamespace = ChargeProxyPort.NAMESPACE)
public class ChargeProxyEndpoint implements ChargeProxyPort {
    private final ChargeProxyService service;

    public ChargeProxyEndpoint(ChargeProxyService service) { this.service = service; }

    @Override
    public SimularRegistroCobrancaI1Response simularRegistroCobrancaI1(
            SimularRegistroCobrancaI1Request request) {
        var result = service.simulateRegistration(new ProxyChargeRequest(
                request.getRequestId(), request.getAmount(), request.getDescription()));
        return new SimularRegistroCobrancaI1Response(
                result.requestId(), result.status().name(), result.protocol());
    }
}
