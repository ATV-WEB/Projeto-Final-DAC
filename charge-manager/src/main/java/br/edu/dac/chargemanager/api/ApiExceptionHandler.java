package br.edu.dac.chargemanager.api;

import br.edu.dac.chargemanager.business.FluxoI1Service.FluxoI1PersistenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.ws.client.WebServiceIOException;
import org.springframework.ws.client.WebServiceTransportException;
import org.springframework.ws.soap.client.SoapFaultClientException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestControllerAdvice
public class ApiExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail invalid(MethodArgumentNotValidException exception) {
        var detail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Revise os campos enviados.");
        detail.setTitle("Payload inválido");
        detail.setProperty("erros", exception.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage()).toList());
        return detail;
    }

    @ExceptionHandler({SoapFaultClientException.class, WebServiceIOException.class, WebServiceTransportException.class})
    ProblemDetail proxyFailure(Exception exception) {
        log.warn("Falha na chamada SOAP ao Charge Proxy: {}", exception.getMessage(), exception);
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, "Não foi possível concluir a chamada SOAP ao Charge Proxy.");
    }

    @ExceptionHandler(FluxoI1PersistenceException.class)
    ProblemDetail persistenceFailure(FluxoI1PersistenceException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Falha na persistência JDBC.");
    }
}
