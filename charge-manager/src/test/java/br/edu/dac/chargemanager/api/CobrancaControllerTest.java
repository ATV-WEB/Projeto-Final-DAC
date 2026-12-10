package br.edu.dac.chargemanager.api;

import br.edu.dac.chargemanager.business.FluxoI1Service;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import jakarta.xml.ws.WebServiceException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class CobrancaControllerTest {
    private final FluxoI1Service service = mock(FluxoI1Service.class);
    private final LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        validator.afterPropertiesSet();
        mvc = MockMvcBuilders.standaloneSetup(new CobrancaController(service))
                .setControllerAdvice(new ApiExceptionHandler()).setValidator(validator).build();
    }

    @AfterEach
    void tearDown() { validator.close(); }

    @Test
    void returnsCreatedAndConsolidatedFlowResult() throws Exception {
        var customerId = UUID.randomUUID();
        var chargeId = UUID.randomUUID();
        when(service.executar(eq("Ana"), eq("ana@example.test"), eq("12345678901"),
                eq(new BigDecimal("25.90")), eq("Smoke I1")))
                .thenReturn(new FluxoI1Service.FluxoI1Result(customerId, chargeId,
                        new BigDecimal("25.90"), "REGISTERED", OffsetDateTime.parse("2026-12-09T10:00:00Z"),
                        "REGISTERED", "protocol-1", "CONFIRMADA"));

        mvc.perform(post("/api/v1/cobrancas/teste-i1").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Ana\",\"email\":\"ana@example.test\",\"cpf\":\"12345678901\",\"valor\":25.90,\"descricao\":\"Smoke I1\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.clienteId").value(customerId.toString()))
                .andExpect(jsonPath("$.cobrancaId").value(chargeId.toString()))
                .andExpect(jsonPath("$.statusProxy").value("REGISTERED"))
                .andExpect(jsonPath("$.protocoloProxy").value("protocol-1"))
                .andExpect(jsonPath("$.persistencia").value("CONFIRMADA"));
    }

    @Test
    void rejectsInvalidPayloadWithoutStartingFlow() throws Exception {
        mvc.perform(post("/api/v1/cobrancas/teste-i1").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"\",\"email\":\"bad\",\"cpf\":\"12\",\"valor\":0,\"descricao\":\"\"}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void mapsProxyCommunicationFailureToBadGateway() throws Exception {
        when(service.executar(anyString(), anyString(), anyString(), any(), anyString()))
                .thenThrow(new WebServiceException("Proxy indisponível"));

        mvc.perform(post("/api/v1/cobrancas/teste-i1").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Ana\",\"email\":\"ana@example.test\",\"cpf\":\"12345678901\",\"valor\":25.90,\"descricao\":\"Smoke I1\"}"))
                .andExpect(status().isBadGateway());
    }
}
