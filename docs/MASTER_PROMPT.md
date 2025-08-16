# Flight Booking Service - Complete Documentation

## 🎯 Master Prompt for Generating Similar Enterprise Systems

If you want to recreate this Flight Booking Service or generate a similar enterprise-grade system, use this comprehensive prompt:

### **Principal Engineer Level Prompt:**

```
As a Principal Engineer, design and implement a Flight Booking Service with the following requirements:

## Core Requirements:
1. **4 Microservices Architecture**: Admin, Search Service, Booking Service, Notification Service
2. **Focus on Booking Service** with complete implementation including:
   - Redis distributed locking to prevent overbooking using atomic operations
   - Seat counter management with 10-minute booking expiration
   - Multi-hop flight support (connecting flights with stopovers)
   - Optional seat selection with intelligent auto-assignment fallback
   - Addon system using Decorator pattern (extra luggage, meals, priority boarding)

## Technical Stack & Architecture:
1. **Framework**: Spring Boot 3.5.4 with Java 17
2. **Database**: MySQL 8.0+ with JPA/Hibernate entities and relationships
3. **Cache & Locking**: Redis with Redisson client for distributed operations
4. **Documentation**: OpenAPI 3.0 with interactive Swagger UI
5. **Build System**: Maven with comprehensive dependency management
6. **Code Quality**: Lombok for boilerplate reduction and clean code

## Mandatory Design Patterns:
1. **Strategy Pattern**: Dynamic vs Fixed pricing strategies with pluggable algorithms
2. **Decorator Pattern**: Booking addons with cumulative price calculation
3. **Repository Pattern**: Clean data access layer abstraction
4. **Service Layer Pattern**: Business logic separation and encapsulation

## Enterprise Features:
1. **Concurrency Control**: Redis distributed locks with atomic seat counters
2. **Multi-hop Flight Support**: Handle connecting flights (e.g., DEL → BOM → COK)
3. **Intelligent Seat Management**: Auto-assignment algorithms or manual selection
4. **Dynamic Pricing Engine**: Demand-based pricing with seat class multipliers
5. **Complete Booking Lifecycle**: Search → Reserve → Confirm → Cancel with proper state management
6. **Professional REST APIs**: Complete CRUD operations with proper HTTP status codes
7. **Automatic Expiration**: Scheduled cleanup of expired bookings with seat release

## Database Design Requirements:
- **Indian Aviation Context**: Use realistic Indian airports (DEL, BOM, BLR, CCU, MAA, HYD, COK)
- **Major Indian Airlines**: Air India, IndiGo, Vistara, SpiceJet, Akasa Air, GoFirst
- **Realistic Pricing**: ₹4,500-12,500 based on actual Indian domestic routes
- **Complete Schema**: Flights, Schedules, Hops, Seats, Bookings with proper foreign key relationships
- **Sample Data**: Pre-populated database with realistic flight schedules and pricing
- **Multi-class Seating**: ECONOMY, PREMIUM_ECONOMY, BUSINESS, FIRST with appropriate multipliers

## Critical Implementation Requirements:
1. **Zero Overbooking**: Redis atomic operations with proper rollback mechanisms
2. **Seat Class Hierarchy**: Proper pricing multipliers (1.0x, 1.5x, 2.5x, 4.0x)
3. **Booking Expiration Logic**: 10-minute timeout with automatic seat inventory restoration
4. **Enterprise-Grade Documentation**: Comprehensive JavaDoc for all classes and methods
5. **Structured Logging**: Professional logging with SLF4J and proper log levels
6. **Input Validation**: Jakarta Bean Validation with meaningful error messages
7. **Transaction Management**: ACID compliance with proper rollback support

## REST API Design:
1. **Flight Search Endpoint**: `/api/v1/flights/search` with advanced filtering and sorting
2. **Booking Operations**: Full CRUD with `/api/v1/bookings` endpoints
3. **Interactive Documentation**: OpenAPI 3.0 with Swagger UI and live testing capability
4. **Health Monitoring**: Spring Actuator endpoints for system health checks
5. **Proper HTTP Semantics**: Correct status codes, headers, and REST conventions

## Additional Enterprise Requirements:
1. **Database Setup Automation**: Complete SQL schema and sample data scripts
2. **Environment Configuration**: Production-ready application properties
3. **Error Handling Strategy**: Graceful degradation with meaningful error responses
4. **Performance Optimization**: Proper indexing, caching, and query optimization
5. **Security Considerations**: Input validation, SQL injection prevention
6. **Monitoring & Observability**: Logging, metrics, and health checks

## Quality & Documentation Standards:
1. **Professional JavaDoc**: Every class, method, and complex algorithm documented
2. **Comprehensive README**: Setup instructions, API examples, troubleshooting guide
3. **Database Documentation**: Schema diagrams, relationship explanations, sample queries
4. **Configuration Guide**: Environment setup for development, staging, production
5. **API Examples**: Complete curl commands and response examples
6. **Troubleshooting Section**: Common issues and their solutions

## Deliverables Expected:
- **Complete Spring Boot Application** with all dependencies configured
- **Production-Ready Database** with schema, sample data, and setup scripts
- **Interactive API Documentation** with OpenAPI/Swagger integration
- **Enterprise-Grade Code Quality** with proper exception handling
- **Comprehensive Documentation** including architecture decisions
- **Setup Automation** with shell scripts and configuration templates

## Success Criteria:
The system should handle real-world enterprise scenarios including:
- Concurrent booking attempts from multiple users
- Payment processing failures with proper rollback
- Network timeouts and service degradation
- Database connection issues and recovery
- Booking expiration and automatic cleanup
- Multi-hop flight complexity with proper seat allocation across segments

Focus on production-ready code quality, proper architectural patterns, and enterprise-grade reliability. The system should be deployable in a real airline booking environment with proper monitoring, logging, and error handling.
```

### **Concise Version for Quick Generation:**

```
Create an enterprise Flight Booking Service with Spring Boot 3.x featuring:

**Tech Stack**: Java 17, MySQL, Redis, Maven, Lombok, OpenAPI/Swagger
**Design Patterns**: Strategy (pricing), Decorator (addons), Repository, Service layers
**Core Features**: 
- Redis distributed locking to prevent overbooking
- Multi-hop flights with connecting segments
- Auto seat assignment with manual override
- 10-minute booking expiration with cleanup
- Dynamic pricing based on demand and seat class

**Indian Aviation Context**: 
- Airports: DEL, BOM, BLR, CCU, MAA, HYD
- Airlines: Air India, IndiGo, Vistara, SpiceJet
- Realistic pricing: ₹4,500-12,500 per route
- Complete database with sample flight schedules

**Requirements**:
- Professional JavaDoc documentation
- Complete REST APIs with Swagger UI
- Database setup scripts with sample data
- Redis atomic operations for concurrency
- Transaction management with rollback
- Comprehensive README with examples

Deliver production-ready code with proper error handling, logging, and monitoring capabilities.
```

## 🏗 Key Success Factors

### **What Made This Implementation Successful:**

1. **Specific Technical Requirements**
   - Exact technology versions (Spring Boot 3.5.4, Java 17)
   - Clear database choice (MySQL) with ORM (JPA/Hibernate)
   - Specific caching solution (Redis with Redisson)

2. **Design Pattern Clarity**
   - Explicitly requested Strategy and Decorator patterns
   - Clear use cases for each pattern
   - Integration points between patterns

3. **Real-World Context**
   - Indian aviation industry specifics
   - Realistic airports, airlines, and pricing
   - Actual flight routes and schedules

4. **Enterprise-Grade Features**
   - Concurrency control with Redis
   - Distributed locking mechanisms
   - Automatic cleanup and expiration
   - Professional documentation standards

5. **Complete Ecosystem**
   - Database schema and sample data
   - API documentation with Swagger
   - Configuration for multiple environments
   - Setup automation scripts

6. **Quality Standards**
   - JavaDoc documentation requirements
   - Error handling specifications
   - Transaction management needs
   - Logging and monitoring expectations

## 🎨 Prompt Variations for Different Scenarios

### **For E-commerce Platform:**
```
Create an enterprise E-commerce Platform with Spring Boot featuring Redis distributed inventory management, multi-warehouse support, dynamic pricing strategies, and order processing pipelines. Include Indian market context with realistic product catalogs and pricing.
```

### **For Hotel Booking System:**
```
Design a Hotel Booking Service with room inventory management, Redis-based overbooking prevention, multi-property support, dynamic rate calculation, and seasonal pricing strategies. Use Indian hotel chains and realistic pricing models.
```

### **For Event Ticketing Platform:**
```
Build an Event Ticketing System with seat selection, Redis-based concurrent booking prevention, tier-based pricing, addon services (parking, merchandise), and automatic ticket expiration. Include Indian venues and event types.
```

## 🚀 Replication Instructions

To generate a similar system:

1. **Use the Master Prompt** with your specific domain requirements
2. **Specify Technology Stack** exactly (versions, frameworks, databases)
3. **Define Design Patterns** and their specific use cases
4. **Include Real-World Context** (geographic, industry-specific data)
5. **Request Complete Documentation** (JavaDoc, README, setup guides)
6. **Specify Quality Standards** (error handling, logging, testing)
7. **Ask for Automation** (setup scripts, configuration files)

The key is providing **comprehensive requirements** rather than vague descriptions, leading to production-ready, enterprise-grade implementations.
