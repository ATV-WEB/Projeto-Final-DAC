package br.edu.dac.chargemanager.api;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {
    @Bean
    OpenAPI chargeManagerOpenApi() {
        return new OpenAPI().info(new Info().title("Charge Manager API")
                .version("I1").description("API REST do fluxo integrado do Charge Manager."));
    }
}
