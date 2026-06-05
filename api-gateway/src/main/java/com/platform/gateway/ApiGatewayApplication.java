package com.platform.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * API Gateway — single entry point for all client requests.
 *
 * Routes are defined in application.yml using the lb:// scheme.
 * Spring Cloud LoadBalancer resolves lb://SERVICE-NAME to a live
 * instance discovered through Eureka, providing client-side load balancing.
 *
 * No @EnableDiscoveryClient annotation is needed in Spring Boot 3.x —
 * auto-configuration picks it up from the classpath.
 */
@SpringBootApplication
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
