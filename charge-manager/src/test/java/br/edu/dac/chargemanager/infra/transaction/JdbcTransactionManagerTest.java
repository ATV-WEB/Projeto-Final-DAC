package br.edu.dac.chargemanager.infra.transaction;

import br.edu.dac.chargemanager.infra.exception.ErroPersistenciaException;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JdbcTransactionManagerTest {
    private final DataSource dataSource = mock(DataSource.class);
    private final Connection connection = mock(Connection.class);
    private final JdbcTransactionManager manager = new JdbcTransactionManager(dataSource);

    @Test
    void disablesAutoCommitAndCommitsOnSuccess() throws Exception {
        when(dataSource.getConnection()).thenReturn(connection);

        var result = manager.executar(conn -> "saved");

        assertEquals("saved", result);
        verify(connection).setAutoCommit(false);
        verify(connection).commit();
        verify(connection, never()).rollback();
        verify(connection).close();
    }

    @Test
    void rollsBackAndWrapsSqlFailure() throws Exception {
        when(dataSource.getConnection()).thenReturn(connection);
        var failure = new SQLException("insert failed");

        var thrown = assertThrows(ErroPersistenciaException.class,
                () -> manager.executar(conn -> { throw failure; }));

        assertSame(failure, thrown.getCause());
        verify(connection).setAutoCommit(false);
        verify(connection, never()).commit();
        verify(connection).rollback();
        verify(connection).close();
    }

    @Test
    void preservesOriginalFailureIfRollbackAlsoFails() throws Exception {
        when(dataSource.getConnection()).thenReturn(connection);
        var failure = new SQLException("insert failed");
        var rollbackFailure = new SQLException("rollback failed");
        doThrow(rollbackFailure).when(connection).rollback();

        var thrown = assertThrows(ErroPersistenciaException.class,
                () -> manager.executar(conn -> { throw failure; }));

        assertSame(failure, thrown.getCause());
        assertArrayEquals(new Throwable[]{rollbackFailure}, failure.getSuppressed());
    }
}
