package br.edu.dac.chargeproxy;

import org.springframework.cloud.openfeign.FeignClient;

/** Integração externa reservada para a iteração I2. */
@FeignClient(name = "asaas", url = "${asaas.api-url:https://sandbox.asaas.com/api/v3}")
public interface AsaasFeignClient {
    // TODO I2: declarar operações PIX quando a integração externa for implementada.
}
