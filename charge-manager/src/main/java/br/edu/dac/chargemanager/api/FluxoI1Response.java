package br.edu.dac.chargemanager.api;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Schema(name = "FluxoI1Response", description = "Confirmação da chamada SOAP e da cobrança persistida.")
public record FluxoI1Response(
        UUID clienteId,
        UUID cobrancaId,
        BigDecimal valor,
        String statusCobranca,
        OffsetDateTime criadoEm,
        String statusProxy,
        String protocoloProxy,
        String persistencia) { }
