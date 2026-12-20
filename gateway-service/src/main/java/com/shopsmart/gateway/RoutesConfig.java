package com.shopsmart.gateway;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RoutesConfig {

    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder,
            @Value("${produit.url:http://localhost:8081}") String produits,
            @Value("${commande.url:http://localhost:8082}") String commandes) {
        return builder.routes()
                .route("catalogue", r -> r.path("/api/produits/**").uri(produits))
                .route("commandes", r -> r.path("/api/commandes/**").uri(commandes))
                .build();
    }
}
