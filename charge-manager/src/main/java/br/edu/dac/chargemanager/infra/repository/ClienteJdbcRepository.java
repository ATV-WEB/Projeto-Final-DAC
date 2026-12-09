package br.edu.dac.chargemanager.infra.repository;

import br.edu.dac.chargemanager.infra.exception.ErroPersistenciaException;
import br.edu.dac.chargemanager.infra.model.Cliente;
import br.edu.dac.chargemanager.infra.transaction.JdbcTransactionManager;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import java.util.UUID;

@Repository
public class ClienteJdbcRepository {
    private static final String INSERT = """
            INSERT INTO clientes (nome, email, cpf)
            VALUES (?, ?, ?)
            RETURNING id, nome, email, cpf, criado_em
            """;

    private final DataSource dataSource;
    private final JdbcTransactionManager transactionManager;

    public ClienteJdbcRepository(DataSource dataSource, JdbcTransactionManager transactionManager) {
        this.dataSource = dataSource;
        this.transactionManager = transactionManager;
    }

    public Cliente salvar(String nome, String email, String cpf) {
        return transactionManager.executar(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(INSERT)) {
                statement.setString(1, nome);
                statement.setString(2, email);
                statement.setString(3, cpf);
                try (ResultSet resultSet = statement.executeQuery()) {
                    if (!resultSet.next()) {
                        throw new SQLException("O INSERT do cliente não retornou o registro criado");
                    }
                    return mapear(resultSet);
                }
            }
        });
    }

    public Optional<Cliente> buscarPorId(UUID id) {
        String sql = "SELECT id, nome, email, cpf, criado_em FROM clientes WHERE id = ?";
        try (var connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setObject(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(mapear(resultSet)) : Optional.empty();
            }
        } catch (SQLException exception) {
            throw new ErroPersistenciaException("Falha ao consultar cliente", exception);
        }
    }

    private Cliente mapear(ResultSet resultSet) throws SQLException {
        var timestamp = resultSet.getObject("criado_em", java.time.OffsetDateTime.class);
        return new Cliente(resultSet.getObject("id", UUID.class), resultSet.getString("nome"),
                resultSet.getString("email"), resultSet.getString("cpf"), timestamp);
    }
}
