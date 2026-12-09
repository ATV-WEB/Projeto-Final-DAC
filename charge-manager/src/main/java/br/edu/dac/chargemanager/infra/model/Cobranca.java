package br.edu.dac.chargemanager.infra.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record Cobranca(
        UUID id,
        UUID clienteId,
        BigDecimal valor,
        String status,
        String codigoPix,
        String txidExterno,
        OffsetDateTime criadoEm,
        OffsetDateTime atualizadoEm) { }
