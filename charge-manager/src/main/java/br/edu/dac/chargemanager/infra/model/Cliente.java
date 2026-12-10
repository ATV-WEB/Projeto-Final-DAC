package br.edu.dac.chargemanager.infra.model;

import java.time.OffsetDateTime;
import java.util.UUID;

public record Cliente(UUID id, String nome, String email, String cpf, OffsetDateTime criadoEm) { }
