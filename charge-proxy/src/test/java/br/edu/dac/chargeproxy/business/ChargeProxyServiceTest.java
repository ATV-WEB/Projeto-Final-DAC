package br.edu.dac.chargeproxy.business;

import br.edu.dac.chargeproxy.domain.ProxyChargeRequest;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ChargeProxyServiceTest {
    private final ChargeProxyService service = new ChargeProxyService();

    @Test
    void registersValidSystemRequestAndReturnsStableProtocol() {
        var request = new ProxyChargeRequest("smoke-001", new BigDecimal("25.90"), "Smoke I1");

        var first = service.simulateRegistration(request);
        var second = service.simulateRegistration(request);

        assertEquals("smoke-001", first.requestId());
        assertEquals("REGISTERED", first.status().name());
        assertNotNull(first.protocol());
        assertEquals(first.protocol(), second.protocol());
    }

    @Test
    void rejectsInvalidIdAmountAndDescription() {
        assertThrows(IllegalArgumentException.class, () -> service.simulateRegistration(
                new ProxyChargeRequest("bad id", BigDecimal.ONE, "valid")));
        assertThrows(IllegalArgumentException.class, () -> service.simulateRegistration(
                new ProxyChargeRequest("valid", BigDecimal.ZERO, "valid")));
        assertThrows(IllegalArgumentException.class, () -> service.simulateRegistration(
                new ProxyChargeRequest("valid", new BigDecimal("1.001"), "valid")));
        assertThrows(IllegalArgumentException.class, () -> service.simulateRegistration(
                new ProxyChargeRequest("valid", BigDecimal.ONE, " ")));
    }
}
