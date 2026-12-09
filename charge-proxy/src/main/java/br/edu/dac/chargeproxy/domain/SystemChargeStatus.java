package br.edu.dac.chargeproxy.domain;

/** Estados internos do sistema; independentes de qualquer gateway externo. */
public enum SystemChargeStatus {
    PENDING, REGISTERED, CANCELED, PAID
}
