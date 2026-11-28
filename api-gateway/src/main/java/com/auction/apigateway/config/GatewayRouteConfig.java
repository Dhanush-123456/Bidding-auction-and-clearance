package com.auction.apigateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayRouteConfig {

    @Bean
    RouteLocator serviceRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("auth-service", route -> route
                        .path("/api/auth/**")
                        .uri("lb://AUTH-SERVICE"))
                .route("auction-service", route -> route
                        .path("/api/auctions/**")
                        .uri("lb://AUCTION-SERVICE"))
                .route("bidding-service", route -> route
                        .path("/api/bids/**")
                        .uri("lb://BIDDING-SERVICE"))
                .route("clearance-service", route -> route
                        .path("/api/clearance/**")
                        .uri("lb://CLEARANCE-SERVICE"))
                .build();
    }
}
