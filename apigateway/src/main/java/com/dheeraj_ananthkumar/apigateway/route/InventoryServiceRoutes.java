package com.dheeraj_ananthkumar.apigateway.route;

import org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RequestPredicates;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions.uri;
import static org.springframework.cloud.gateway.server.mvc.filter.FilterFunctions.setPath;
import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;
import static org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions.http;

@Configuration
public class InventoryServiceRoutes {

//    @Bean
//    public RouterFunction<ServerResponse> inventoryRoutes() {
//        return route("inventory-service")
//                // Route for Venue
//                .route(RequestPredicates.path("/api/v1/inventory/venue/{venueId}"), http())
//                .before(uri("http://localhost:8080"))
//
//                // Route for Event
//                .route(RequestPredicates.path("/api/v1/inventory/event/{eventId}"), http())
//                .before(uri("http://localhost:8080"))
//
//                .build();
//    }

//    @Bean
//    public RouterFunction<ServerResponse> inventoryServiceRoutes() {
//        return route("inventory-service")
//                // Matches ALL GET/PUT/POST requests starting with /api/v1/inventory/
//                .route(path("/api/v1/inventory/**"), http())
//                .before(uri("http://localhost:8080"))
//                .build();
//    }
    @Bean
    public RouterFunction<ServerResponse> inventoryRoutes() {
        return route("inventory-service-explicit")
                .GET("/api/v1/inventory/events", http())
                .GET("/api/v1/inventory/venue/{venueId}", http())
                .GET("/api/v1/inventory/events/{eventId}", http())
                .PUT("/api/v1/inventory/events/{eventId}/capacity/{capacity}", http())
                .before(uri("http://localhost:8080"))
                .build();
    }
    @Bean
    public RouterFunction<ServerResponse> inventoryServiceApiDocs() {
        return GatewayRouterFunctions.route("inventory-service-api-docs")
                .route(RequestPredicates.path("/docs/inventoryservice/v3/api-docs"),
                        HandlerFunctions.http()).before(uri("http://localhost:8080"))
                .filter(setPath("/v3/api-docs"))
                .build();
    }
}