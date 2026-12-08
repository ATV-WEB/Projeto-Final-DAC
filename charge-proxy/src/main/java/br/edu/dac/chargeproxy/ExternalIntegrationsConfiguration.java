package br.edu.dac.chargeproxy;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Configuração isolada para integrações que serão ativadas nas próximas iterações. */
@ConfigurationProperties(prefix = "integrations.webhook")
public class ExternalIntegrationsConfiguration {
    /** TODO I2: validar o Bearer Token ao implementar o endpoint de webhook. */
    private String authToken = "";

    public String getAuthToken() { return authToken; }
    public void setAuthToken(String authToken) { this.authToken = authToken; }
}
