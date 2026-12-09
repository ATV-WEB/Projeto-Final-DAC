package br.edu.dac.chargeproxy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.ws.config.annotation.EnableWs;

@SpringBootApplication
@EnableWs
@EnableFeignClients
@ConfigurationPropertiesScan
public class ChargeProxyApplication {
    public static void main(String[] args) {
        SpringApplication.run(ChargeProxyApplication.class, args);
    }
}
