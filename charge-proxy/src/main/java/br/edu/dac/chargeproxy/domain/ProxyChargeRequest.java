package br.edu.dac.chargeproxy.domain;

import java.math.BigDecimal;

public record ProxyChargeRequest(String requestId, BigDecimal amount, String description) { }
