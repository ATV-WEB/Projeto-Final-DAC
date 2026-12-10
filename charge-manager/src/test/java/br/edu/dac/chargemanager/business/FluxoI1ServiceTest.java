package br.edu.dac.chargemanager.business;

import br.edu.dac.chargemanager.business.client.ChargeProxySoapClient;
import br.edu.dac.chargemanager.infra.model.Cliente;
import br.edu.dac.chargemanager.infra.model.Cobranca;
import br.edu.dac.chargemanager.infra.repository.ClienteJdbcRepository;
import br.edu.dac.chargemanager.infra.repository.CobrancaJdbcRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FluxoI1ServiceTest {
    @Mock ChargeProxySoapClient proxy;
    @Mock ClienteJdbcRepository clientes;
    @Mock CobrancaJdbcRepository cobrancas;
    @InjectMocks FluxoI1Service service;

    @Test
    void callsProxyThenPersistsAndReadsBackCharge() {
        var customerId = UUID.randomUUID();
        var chargeId = UUID.randomUUID();
        var createdAt = OffsetDateTime.now();
        var amount = new BigDecimal("25.90");
        when(proxy.simularRegistro(anyString(), eq(amount), eq("Smoke I1")))
                .thenReturn(new ChargeProxySoapClient.ProxyResult("REGISTERED", "protocol-1"));
        when(clientes.salvar("Ana", "ana@example.test", "12345678901"))
                .thenReturn(new Cliente(customerId, "Ana", "ana@example.test", "12345678901", createdAt));
        var charge = new Cobranca(chargeId, customerId, amount, "REGISTERED", null, null, createdAt, createdAt);
        when(cobrancas.salvarRegistroTesteI1(customerId, amount)).thenReturn(charge);
        when(cobrancas.buscarPorId(chargeId)).thenReturn(Optional.of(charge));

        var result = service.executar("Ana", "ana@example.test", "12345678901", amount, "Smoke I1");

        assertEquals(customerId, result.clienteId());
        assertEquals(chargeId, result.cobrancaId());
        assertEquals("REGISTERED", result.statusProxy());
        assertEquals("protocol-1", result.protocoloProxy());
        assertEquals("CONFIRMADA", result.persistencia());
        InOrder order = inOrder(proxy, clientes, cobrancas);
        order.verify(proxy).simularRegistro(anyString(), eq(amount), eq("Smoke I1"));
        order.verify(clientes).salvar("Ana", "ana@example.test", "12345678901");
        order.verify(cobrancas).salvarRegistroTesteI1(customerId, amount);
        order.verify(cobrancas).buscarPorId(chargeId);
    }

    @Test
    void doesNotWriteToDatabaseWhenProxyDoesNotRegister() {
        when(proxy.simularRegistro(anyString(), any(), anyString()))
                .thenReturn(new ChargeProxySoapClient.ProxyResult("PENDING", "protocol-1"));

        assertThrows(IllegalStateException.class, () -> service.executar(
                "Ana", "ana@example.test", "12345678901", new BigDecimal("1.00"), "Smoke I1"));
        verifyNoInteractions(clientes, cobrancas);
    }
}
