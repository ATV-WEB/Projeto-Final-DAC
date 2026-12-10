package br.edu.dac.chargemanager.infra.repository;

import br.edu.dac.chargemanager.infra.exception.ErroPersistenciaException;
import br.edu.dac.chargemanager.infra.model.Cobranca;
import br.edu.dac.chargemanager.infra.transaction.JdbcTransactionManager;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import java.util.UUID;

@Repository
public class CobrancaJdbcRepository {
    private static final String INSERT_TESTE_I1 = """
            INSERT INTO cobrancas (cliente_id, valor, status)
            VALUES (?, ?, 'REGISTERED')
            RETURNING id, cliente_id, valor, status, codigo_pix, txid_externo, criado_em, atualizado_em
            """;

    private final DataSource dataSource;
    private final JdbcTransactionManager transactionManager;

    public CobrancaJdbcRepository(DataSource dataSource, JdbcTransactionManager transactionManager) {
        this.dataSource = dataSource;
        this.transactionManager = transactionManager;
    }

    /** Persists the successful I1 proxy flow result against an existing client. */
    public Cobranca salvarRegistroTesteI1(UUID clienteId, BigDecimal valor) {
        return transactionManager.executar(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(INSERT_TESTE_I1)) {
                statement.setObject(1, clienteId);
                statement.setBigDecimal(2, valor);
                try (ResultSet resultSet = statement.executeQuery()) {
                    if (!resultSet.next()) {
                        throw new SQLException("O INSERT da cobrança não retornou o registro criado");
                    }
                    return mapear(resultSet);
                }
            }
        });
    }

    public Optional<Cobranca> buscarPorId(UUID id) {
        String sql = """
                SELECT id, cliente_id, valor, status, codigo_pix, txid_externo, criado_em, atualizado_em
                FROM cobrancas WHERE id = ?
                """;
        try (var connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setObject(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(mapear(resultSet)) : Optional.empty();
            }
        } catch (SQLException exception) {
            throw new ErroPersistenciaException("Falha ao consultar cobrança", exception);
        }
    }

    // TODO: I3 — atualizar status da cobrança conforme a máquina de estados do domínio.
    // TODO: I2 — consultar cobrança pelo identificador externo do ASAAS.
    private Cobranca mapear(ResultSet resultSet) throws SQLException {
        return new Cobranca(resultSet.getObject("id", UUID.class),
                resultSet.getObject("cliente_id", UUID.class), resultSet.getBigDecimal("valor"),
                resultSet.getString("status"), resultSet.getString("codigo_pix"),
                resultSet.getString("txid_externo"),
                resultSet.getObject("criado_em", java.time.OffsetDateTime.class),
                resultSet.getObject("atualizado_em", java.time.OffsetDateTime.class));
    }
}
