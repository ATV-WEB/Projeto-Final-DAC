package br.edu.dac.chargemanager.api;

import br.edu.dac.chargemanager.business.FluxoI1Service;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/cobrancas")
@Tag(name = "Fluxo I1", description = "Orquestração REST, SOAP e persistência JDBC.")
public class CobrancaController {
    private final FluxoI1Service service;
    public CobrancaController(FluxoI1Service service) { this.service = service; }

    @PostMapping(value = "/teste-i1", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Executa o fluxo ponta a ponta I1", description = "Valida os dados, chama o Charge Proxy por SOAP e grava/consulta cliente e cobrança no PostgreSQL.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Proxy respondeu e cobrança persistida."),
            @ApiResponse(responseCode = "400", description = "Payload inválido."),
            @ApiResponse(responseCode = "502", description = "Falha na comunicação SOAP com o Proxy."),
            @ApiResponse(responseCode = "500", description = "Falha ao persistir ou consultar os dados.")})
    public FluxoI1Response executar(@Valid @RequestBody FluxoI1Request request) {
        var result = service.executar(request.nome(), request.email(), request.cpf(), request.valor(), request.descricao());
        return new FluxoI1Response(result.clienteId(), result.cobrancaId(), result.valor(), result.statusCobranca(),
                result.criadoEm(), result.statusProxy(), result.protocoloProxy(), result.persistencia());
    }
}
