
package com.isil.edu.pe.pedidos.reportes.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient pedidosServiceRestClient(
            @Value("${services.pedidos.url:http://localhost:8085}")
            String pedidosUrl) {

        return RestClient.builder()
                .baseUrl(pedidosUrl)
                .build();
    }
}
