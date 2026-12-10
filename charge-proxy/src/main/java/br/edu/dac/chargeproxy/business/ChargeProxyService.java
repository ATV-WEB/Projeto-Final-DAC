package br.edu.dac.chargeproxy.business;

import br.edu.dac.chargeproxy.domain.ProxyChargeRequest;
import br.edu.dac.chargeproxy.domain.ProxyChargeResponse;
import br.edu.dac.chargeproxy.domain.SystemChargeStatus;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Service
public class ChargeProxyService {
    public ProxyChargeResponse simulateRegistration(ProxyChargeRequest request) {
        if (request == null || request.requestId() == null || !request.requestId().matches("[A-Za-z0-9._-]{1,64}")) {
            throw new IllegalArgumentException("requestId deve conter de 1 a 64 caracteres alfanuméricos, '.', '_' ou '-'.");
        }
        if (request.amount() == null || request.amount().signum() <= 0 || request.amount().scale() > 2) {
            throw new IllegalArgumentException("amount deve ser positivo e possuir no máximo duas casas decimais.");
        }
        if (request.description() == null || request.description().isBlank() || request.description().length() > 200) {
            throw new IllegalArgumentException("description deve conter de 1 a 200 caracteres.");
        }

        var seed = (request.requestId() + ":" + request.amount().toPlainString() + ":" + request.description())
                .getBytes(StandardCharsets.UTF_8);
        var protocol = UUID.nameUUIDFromBytes(seed).toString();
        return new ProxyChargeResponse(request.requestId(), SystemChargeStatus.REGISTERED, protocol);
    }
}
