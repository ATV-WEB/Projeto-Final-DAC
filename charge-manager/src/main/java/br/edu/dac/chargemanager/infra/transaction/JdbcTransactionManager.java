package br.edu.dac.chargemanager.infra.transaction;

import br.edu.dac.chargemanager.infra.exception.ErroPersistenciaException;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

/** Executes JDBC writes with an explicit commit/rollback boundary. */
@Component
public class JdbcTransactionManager {
    private final DataSource dataSource;

    public JdbcTransactionManager(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public <T> T executar(Operacao<T> operacao) {
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            try {
                T resultado = operacao.executar(connection);
                connection.commit();
                return resultado;
            } catch (SQLException | RuntimeException exception) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    exception.addSuppressed(rollbackException);
                }
                throw exception;
            }
        } catch (SQLException exception) {
            throw new ErroPersistenciaException("Falha ao executar transação JDBC", exception);
        } catch (RuntimeException exception) {
            if (exception instanceof ErroPersistenciaException) {
                throw exception;
            }
            throw new ErroPersistenciaException("Falha ao executar transação JDBC", exception);
        }
    }

    @FunctionalInterface
    public interface Operacao<T> {
        T executar(Connection connection) throws SQLException;
    }
}
