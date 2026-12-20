package com.shopsmart.order.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class ClientConfig {

    @Bean
    public RestClient produitClient(@Value("${produit.url}") String url) {
        SimpleClientHttpRequestFactory fabrique = new SimpleClientHttpRequestFactory();
        fabrique.setConnectTimeout(1000);   // 1 s pour établir la connexion
        fabrique.setReadTimeout(2000);      // 2 s pour obtenir la réponse
        return RestClient.builder().baseUrl(url).requestFactory(fabrique).build();
    }
}
