package br.edu.dac.chargeproxy;

import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.ws.config.annotation.WsConfigurerAdapter;
import org.springframework.ws.transport.http.MessageDispatcherServlet;
import org.springframework.ws.wsdl.wsdl11.DefaultWsdl11Definition;
import org.springframework.xml.xsd.SimpleXsdSchema;
import org.springframework.xml.xsd.XsdSchema;

@Configuration
public class SoapWebServiceConfiguration extends WsConfigurerAdapter {
    public static final String NAMESPACE_URI = "http://dac.projeto.edu.br/proxy/ws";

    @Bean
    public ServletRegistrationBean<MessageDispatcherServlet> messageDispatcherServlet(ApplicationContext context) {
        var servlet = new MessageDispatcherServlet();
        servlet.setApplicationContext(context);
        servlet.setTransformWsdlLocations(true);
        return new ServletRegistrationBean<>(servlet, "/ws/*");
    }

    @Bean(name = "chargeProxy")
    public DefaultWsdl11Definition chargeProxyWsdl(XsdSchema chargeProxySchema) {
        var definition = new DefaultWsdl11Definition();
        definition.setPortTypeName("ChargeProxyPort");
        definition.setLocationUri("/ws");
        definition.setTargetNamespace(NAMESPACE_URI);
        definition.setSchema(chargeProxySchema);
        return definition;
    }

    @Bean
    public XsdSchema chargeProxySchema() {
        return new SimpleXsdSchema(new ClassPathResource("ws/charge-proxy.xsd"));
    }
}
