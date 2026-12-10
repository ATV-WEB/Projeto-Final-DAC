package br.edu.dac.chargeproxy;

import br.edu.dac.chargeproxy.api.ChargeProxyEndpoint;
import org.apache.cxf.Bus;
import org.apache.cxf.jaxws.EndpointImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JaxWsConfiguration {
    @Bean(destroyMethod = "stop")
    public EndpointImpl chargeProxyJaxWsEndpoint(Bus bus, ChargeProxyEndpoint implementation) {
        var endpoint = new EndpointImpl(bus, implementation);
        endpoint.publish("/chargeProxy");
        return endpoint;
    }
}
