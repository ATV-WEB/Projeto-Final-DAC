package br.edu.dac.chargemanager.infra.exception;

public class ErroPersistenciaException extends RuntimeException {
    public ErroPersistenciaException(String message, Throwable cause) {
        super(message, cause);
    }
}
