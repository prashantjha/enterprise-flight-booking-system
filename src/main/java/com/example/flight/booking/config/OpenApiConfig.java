package com.example.flight.booking.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI 3.0 configuration for Flight Booking Service API documentation.
 *
 * This configuration provides comprehensive API documentation using SpringDoc OpenAPI 3.0,
 * which automatically generates interactive API documentation from your Spring Boot REST controllers.
 *
 * Features:
 * - Interactive Swagger UI for API testing
 * - Complete API schema documentation
 * - Request/Response examples
 * - Authentication and authorization documentation
 * - Multi-environment server configuration
 *
 * Access URLs:
 * - Swagger UI: http://localhost:8080/swagger-ui.html
 * - OpenAPI Spec: http://localhost:8080/v3/api-docs
 * - OpenAPI JSON: http://localhost:8080/v3/api-docs.yaml
 *
 * @author Flight Booking System
 * @version 1.0
 * @since 2024-12-01
 */
@Configuration
public class OpenApiConfig {

    @Value("${server.port:8080}")
    private String serverPort;

    /**
     * Configures the OpenAPI specification for the Flight Booking Service.
     *
     * This configuration includes:
     * - API metadata (title, description, version)
     * - Contact information for API support
     * - License information
     * - Server configurations for different environments
     * - Comprehensive API description with features and usage examples
     *
     * @return OpenAPI configuration object
     */
    @Bean
    public OpenAPI flightBookingOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Flight Booking Service API")
                        .description(buildApiDescription())
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Flight Booking System Team")
                                .email("support@flightbooking.com")
                                .url("https://github.com/flight-booking/support"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:" + serverPort)
                                .description("Development Server"),
                        new Server()
                                .url("https://api.flightbooking.com")
                                .description("Production Server"),
                        new Server()
                                .url("https://staging-api.flightbooking.com")
                                .description("Staging Server")
                ));
    }

    /**
     * Builds comprehensive API description with features and usage information.
     *
     * @return Formatted API description string
     */
    private String buildApiDescription() {
        return """
                # Flight Booking Service API
                
                A comprehensive enterprise-grade flight booking system with Redis distributed locking, 
                multi-hop flight support, dynamic pricing, and automatic seat allocation.
                
                ## 🚀 Key Features
                
                ### Core Functionality
                - **Flight Search**: Multi-criteria search with direct and connecting flights
                - **Seat Management**: Automatic assignment or manual seat selection
                - **Multi-hop Flights**: Support for connecting flights with multiple stopovers
                - **Dynamic Pricing**: Real-time demand-based pricing with Strategy pattern
                - **Booking Lifecycle**: Complete booking flow from search to confirmation
                - **Addon Services**: Extra luggage, meals, priority boarding using Decorator pattern
                
                ### Enterprise Features
                - **Redis Distributed Locking**: Prevents overbooking in multi-instance deployments
                - **Automatic Expiration**: 10-minute booking timeout with seat release
                - **Concurrent Safety**: Thread-safe operations with atomic counters
                - **Transaction Management**: ACID compliance for booking operations
                
                ## 🏗 Architecture & Design Patterns
                
                - **Strategy Pattern**: Dynamic vs Fixed pricing strategies
                - **Decorator Pattern**: Booking addons (meals, luggage, priority boarding)
                - **Repository Pattern**: Clean data access layer abstraction
                - **Service Layer Pattern**: Business logic separation and encapsulation
                
                ## 🛫 Indian Aviation Data
                
                The API includes comprehensive Indian aviation data:
                - **Airlines**: Air India, IndiGo, Vistara, SpiceJet, Akasa Air, GoFirst
                - **Routes**: Major Indian routes (DEL-BOM, DEL-BLR, BOM-BLR, etc.)
                - **Multi-hop**: Connecting flights (e.g., DEL → BOM → COK)
                - **Realistic Pricing**: ₹4,500 to ₹12,500 based on routes and classes
                
                ## 🔧 Usage Examples
                
                ### Complete Booking Flow:
                1. **Search flights**: `GET /api/v1/flights/search`
                2. **Create booking**: `POST /api/v1/bookings` 
                3. **Confirm payment**: `POST /api/v1/bookings/{uuid}/confirm`
                
                ### Sample Requests:
                ```bash
                # Search Delhi to Mumbai flights
                GET /api/v1/flights/search?source=DEL&destination=BOM&time=2025-08-20T06:00:00
                
                # Search with preferences  
                GET /api/v1/flights/search?source=DEL&destination=BLR&seatClass=BUSINESS&sortByPrice=true
                
                # Multi-hop flights
                GET /api/v1/flights/search?source=DEL&destination=COK&maxHops=2
                ```
                
                ## 📊 Response Formats
                
                All API responses follow consistent JSON format with proper HTTP status codes:
                - **200**: Success with data
                - **201**: Resource created successfully  
                - **400**: Bad request with validation errors
                - **404**: Resource not found
                - **500**: Internal server error
                
                ## 🔒 Security & Validation
                
                - Input validation using Jakarta Bean Validation
                - Request/Response logging for audit trails
                - Redis-based distributed locking for concurrency control
                - Transaction rollback on booking failures
                
                ## 📞 Support
                
                For API support and questions:
                - Email: support@flightbooking.com
                - Documentation: https://docs.flightbooking.com
                - GitHub Issues: https://github.com/flight-booking/api/issues
                """;
    }
}
