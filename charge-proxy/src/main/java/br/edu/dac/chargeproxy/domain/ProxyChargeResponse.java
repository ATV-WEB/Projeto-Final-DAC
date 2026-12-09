package br.edu.dac.chargeproxy.domain;

public record ProxyChargeResponse(String requestId, SystemChargeStatus status, String protocol) { }
