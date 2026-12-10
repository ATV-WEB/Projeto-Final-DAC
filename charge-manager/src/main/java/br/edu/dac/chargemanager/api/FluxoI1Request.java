package br.edu.dac.chargemanager.api;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Schema(name = "FluxoI1Request", description = "Dados para executar o fluxo integrado I1.")
public record FluxoI1Request(
        @NotBlank @Size(max = 150) @Schema(example = "Maria Silva") String nome,
        @Email @Size(max = 254) @Schema(example = "maria@example.com") String email,
        @Pattern(regexp = "[0-9]{11}") @Schema(example = "12345678901") String cpf,
        @NotNull @DecimalMin(value = "0.01") @Digits(integer = 10, fraction = 2) @Schema(example = "25.90") BigDecimal valor,
        @NotBlank @Size(max = 200) @Schema(example = "Teste integrado I1") String descricao) { }
