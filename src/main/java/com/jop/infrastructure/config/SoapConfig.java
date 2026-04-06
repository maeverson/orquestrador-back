package com.jop.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;
import org.springframework.ws.client.core.WebServiceTemplate;
import org.springframework.ws.transport.http.HttpComponentsMessageSender;

/**
 * SOAP Web Services Configuration
 * Configures WebServiceTemplate for SOAP client operations
 */
@Configuration
public class SoapConfig {

    /**
     * WebServiceTemplate for SOAP operations
     */
    @Bean
    public WebServiceTemplate webServiceTemplate() {
        WebServiceTemplate template = new WebServiceTemplate();
        template.setMessageSender(httpComponentsMessageSender());
        
        // Default timeout configurations
        template.setDefaultUri("http://localhost:8080/soap");
        
        return template;
    }

    /**
     * HTTP message sender with connection pooling
     */
    @Bean
    public HttpComponentsMessageSender httpComponentsMessageSender() {
        HttpComponentsMessageSender messageSender = new HttpComponentsMessageSender();
        
        // Connection timeout (default 5 seconds)
        messageSender.setConnectionTimeout(5000);
        
        // Read timeout (default 30 seconds)
        messageSender.setReadTimeout(30000);
        
        return messageSender;
    }

    /**
     * JAXB2 Marshaller for XML binding
     * Can be customized with specific context paths for JAXB classes
     */
    @Bean
    public Jaxb2Marshaller marshaller() {
        Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
        // Set context path if you have JAXB-annotated classes
        // marshaller.setContextPath("com.jop.soap.generated");
        return marshaller;
    }
}
