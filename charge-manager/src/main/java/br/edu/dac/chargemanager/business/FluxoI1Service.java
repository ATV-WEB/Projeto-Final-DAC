package br.edu.dac.chargemanager.business;

import br.edu.dac.chargemanager.business.client.ChargeProxySoapClient;
import br.edu.dac.chargemanager.infra.repository.ClienteJdbcRepository;
import br.edu.dac.chargemanager.infra.repository.CobrancaJdbcRepository;
import br.edu.dac.chargemanager.infra.exception.ErroPersistenciaException;
import org.springframework.stereotype.Service;
import java.util.UUID;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Service
public class FluxoI1Service {
    private final ChargeProxySoapClient proxyClient;
    private final ClienteJdbcRepository clienteRepository;
    private final CobrancaJdbcRepository cobrancaRepository;

    public FluxoI1Service(ChargeProxySoapClient proxyClient, ClienteJdbcRepository clienteRepository,
                         CobrancaJdbcRepository cobrancaRepository) {
        this.proxyClient = proxyClient;
        this.clienteRepository = clienteRepository;
        this.cobrancaRepository = cobrancaRepository;
    }

    public FluxoI1Result executar(String nome, String email, String cpf, BigDecimal valor, String descricao) {
        var proxy = proxyClient.simularRegistro(UUID.randomUUID().toString(), valor, descricao);
        if (!"REGISTERED".equals(proxy.status())) {
            throw new IllegalStateException("Charge Proxy retornou status inesperado: " + proxy.status());
        }
        try {
            var cliente = clienteRepository.salvar(nome, email, cpf);
            var criada = cobrancaRepository.salvarRegistroTesteI1(cliente.id(), valor);
            var persistida = cobrancaRepository.buscarPorId(criada.id())
                    .orElseThrow(() -> new ErroPersistenciaException("Cobrança criada não foi encontrada na consulta.",
                            new IllegalStateException("A consulta após INSERT não retornou a cobrança.")));
            return new FluxoI1Result(cliente.id(), persistida.id(), persistida.valor(), persistida.status(),
                    persistida.criadoEm(), proxy.status(), proxy.protocol(), "CONFIRMADA");
        } catch (ErroPersistenciaException exception) {
            throw new FluxoI1PersistenceException(exception);
        }
    }

    public record FluxoI1Result(UUID clienteId, UUID cobrancaId, BigDecimal valor, String statusCobranca,
                                OffsetDateTime criadoEm, String statusProxy, String protocoloProxy,
                                String persistencia) { }

    public static class FluxoI1PersistenceException extends RuntimeException {
        public FluxoI1PersistenceException(Throwable cause) { super("Falha ao persistir o fluxo I1.", cause); }
    }
}
