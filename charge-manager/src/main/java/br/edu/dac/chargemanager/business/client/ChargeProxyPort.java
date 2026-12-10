package br.edu.dac.chargemanager.business.client;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;
import jakarta.jws.soap.SOAPBinding;

@WebService(name = "ChargeProxyPort", targetNamespace = ChargeProxyPort.NAMESPACE)
@SOAPBinding(style = SOAPBinding.Style.DOCUMENT, use = SOAPBinding.Use.LITERAL,
        parameterStyle = SOAPBinding.ParameterStyle.BARE)
public interface ChargeProxyPort {
    String NAMESPACE = "http://dac.projeto.edu.br/proxy/ws";

    @WebMethod(operationName = "simularRegistroCobrancaI1")
    @WebResult(name = "simularRegistroCobrancaI1Response", targetNamespace = NAMESPACE,
            partName = "parameters")
    SimularRegistroCobrancaI1Response simularRegistroCobrancaI1(
            @WebParam(name = "simularRegistroCobrancaI1Request", targetNamespace = NAMESPACE,
                    partName = "parameters") SimularRegistroCobrancaI1Request request);
}
