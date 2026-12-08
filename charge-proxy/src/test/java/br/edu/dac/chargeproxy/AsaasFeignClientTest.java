package br.edu.dac.chargeproxy;

import org.junit.jupiter.api.Test;
import org.springframework.cloud.openfeign.FeignClient;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class AsaasFeignClientTest {
    @Test
    void clientIsPreparedForSandboxWithoutMakingExternalCalls() {
        FeignClient annotation = AsaasFeignClient.class.getAnnotation(FeignClient.class);

        assertNotNull(annotation);
        assertEquals("asaas", annotation.name());
        assertEquals("${asaas.api-url:https://sandbox.asaas.com/api/v3}", annotation.url());
    }

    @Test
    void webhookTokenConfigurationDefaultsToEmpty() {
        var configuration = new ExternalIntegrationsConfiguration();

        assertEquals("", configuration.getAuthToken());
        configuration.setAuthToken("sample-token");
        assertEquals("sample-token", configuration.getAuthToken());
    }
}
