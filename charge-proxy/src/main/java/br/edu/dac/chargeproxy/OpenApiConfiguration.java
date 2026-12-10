package br.edu.dac.chargeproxy;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.Paths;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.parameters.RequestBody;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.Operation;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** OpenAPI manually describes the SOAP-over-HTTP contract for Swagger UI. */
@Configuration
public class OpenApiConfiguration {
    private static final String SOAP_REQUEST = """
            <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                              xmlns:proxy="http://dac.projeto.edu.br/proxy/ws">
              <soapenv:Header/>
              <soapenv:Body>
                <proxy:simularRegistroCobrancaI1Request>
                  <proxy:requestId>smoke-001</proxy:requestId>
                  <proxy:amount>25.90</proxy:amount>
                  <proxy:description>Teste I1</proxy:description>
                </proxy:simularRegistroCobrancaI1Request>
              </soapenv:Body>
            </soapenv:Envelope>
            """;

    @Bean
    public OpenAPI chargeProxyOpenApi() {
        var requestContent = new Content().addMediaType("text/xml",
                new MediaType().schema(new Schema<String>().type("string")).example(SOAP_REQUEST));
        var successContent = new Content().addMediaType("text/xml",
                new MediaType().schema(new Schema<String>().type("string")).example("""
                        <soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/">
                          <soap:Body>
                            <simularRegistroCobrancaI1Response xmlns="http://dac.projeto.edu.br/proxy/ws">
                              <requestId>smoke-001</requestId><status>REGISTERED</status><protocol>...</protocol>
                            </simularRegistroCobrancaI1Response>
                          </soap:Body>
                        </soap:Envelope>
                        """));
        var faultContent = new Content().addMediaType("text/xml",
                new MediaType().schema(new Schema<String>().type("string")).example("SOAP Fault: dados da requisição inválidos."));

        var operation = new Operation()
                .operationId("simularRegistroCobrancaI1")
                .summary("Simula o registro inicial de uma cobrança")
                .description("Operação SOAP I1. Valida os dados de domínio do sistema, sem chamar o ASAAS.")
                .requestBody(new RequestBody().required(true).description("Envelope SOAP 1.1")
                        .content(requestContent))
                .responses(new ApiResponses()
                        .addApiResponse("200", new ApiResponse().description("Cobrança simulada e validada.")
                                .content(successContent))
                        .addApiResponse("500", new ApiResponse().description("SOAP Fault; dados inválidos ou falha SOAP.")
                                .content(faultContent)));

        return new OpenAPI()
                .info(new Info().title("Charge Proxy SOAP API").version("I1")
                        .description("Documentação HTTP do contrato JAX-WS SOAP. WSDL: /services/chargeProxy?wsdl"))
                .paths(new Paths().addPathItem("/services/chargeProxy", new PathItem().post(operation)));
    }
}
