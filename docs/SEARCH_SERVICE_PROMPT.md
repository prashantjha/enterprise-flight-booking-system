


# Flight Search Service - Independent Microservice

## 🎯 Master Prompt for Flight Search Service

Use this prompt to generate a dedicated Flight Search Service that's compatible with your existing Flight Booking Service:

### **Principal Engineer Level Prompt for Search Service:**

```
As a Principal Engineer, design and implement a dedicated Flight Search Service as an independent microservice with the following requirements:

## Core Service Purpose:
Create a high-performance, scalable Flight Search Service that:
1. **Handles massive search queries** with sub-second response times
2. **Integrates seamlessly** with existing Flight Booking Service
3. **Scales independently** from booking operations
4. **Provides rich search capabilities** with filtering, sorting, and recommendations

## Technical Stack & Architecture:
1. **Framework**: Spring Boot 3.5.4 with Java 17
2. **Database**: MySQL 8.0+ (read-heavy optimized) + Redis for caching
3. **Search Engine**: Elasticsearch or enhanced MySQL with proper indexing
4. **Cache Strategy**: Multi-layer caching (Redis + In-memory) for performance
5. **API Documentation**: OpenAPI 3.0 with Swagger UI
6. **Build System**: Maven with comprehensive dependency management

## Critical Compatibility Requirements:
**MUST maintain exact compatibility with existing Booking Service DTOs:**

### FlightSearchResult Response Format (EXACT MATCH):
```json
{
  "uuid": "123e4567-e89b-12d3-a456-426614174000",
  "flightNumber": "AI101",
  "airline": "Air India", 
  "departureTime": "2025-08-20T06:00:00",
  "arrivalTime": "2025-08-20T08:15:00",
  "price": 15000.0,
  "numberOfHops": 0,
  "schedules": [
    {
      "scheduleId": 1,
      "source": "DEL",
      "destination": "BOM", 
      "departureTime": "2025-08-20T06:00:00",
      "arrivalTime": "2025-08-20T08:15:00",
      "availableSeats": 45
    }
  ]
}
```

### Search Request Parameters (EXACT MATCH):
- `source` (required): Airport code (DEL, BOM, BLR, etc.)
- `destination` (required): Airport code
- `time` (required): ISO datetime format
- `numberOfSeats` (default=1): Integer
- `sortByPrice` (optional): Boolean
- `maxHops` (optional): Integer (0=direct, 1=one stop, 2=two stops)
- `seatClass` (optional): ECONOMY, BUSINESS, FIRST, PREMIUM_ECONOMY

## Search Service Specific Features:

### 1. Advanced Search Capabilities:
- **Flexible Date Search**: ±3 days, weekend searches, month view
- **Price Range Filtering**: Min/max price bounds
- **Airline Filtering**: Multiple airline selection
- **Duration Filtering**: Maximum travel time limits
- **Departure Time Slots**: Morning, afternoon, evening, night
- **Multi-city Search**: Complex routing with multiple destinations
- **Alternative Airports**: Nearby airport suggestions

### 2. Performance Optimization:
- **Response Time**: Sub-200ms for simple searches, sub-500ms for complex
- **Caching Strategy**: 
  - Popular routes cached for 5 minutes
  - Price data cached for 30 seconds
  - Static data (airports, airlines) cached for 24 hours
- **Database Optimization**: Read replicas, proper indexing, query optimization
- **Connection Pooling**: Optimized for high concurrent read operations

### 3. Search Intelligence:
- **Recommendation Engine**: 
  - Similar routes suggestions
  - Price alerts and trends
  - Best time to book recommendations
  - Alternative date suggestions with price comparison
- **Search Analytics**: Track popular routes, search patterns
- **Auto-complete**: Airport codes and city names
- **Search History**: User-specific search preferences

### 4. Multi-hop Flight Optimization:
- **Intelligent Connection Matching**: Optimal layover times (45min-4hrs)
- **Alliance Partnerships**: Code-share flight handling
- **Connection Feasibility**: Terminal changes, immigration clearance
- **Baggage Transfer**: Through-baggage availability

## Database Design (Optimized for Search):

### Search-Optimized Schema:
```sql
-- Denormalized search index table for performance
CREATE TABLE flight_search_index (
    id BIGINT PRIMARY KEY,
    flight_number VARCHAR(10),
    airline VARCHAR(100), 
    source VARCHAR(10),
    destination VARCHAR(10),
    departure_date DATE,
    departure_time TIME,
    arrival_time TIME,
    duration_minutes INT,
    base_price DECIMAL(10,2),
    available_seats INT,
    aircraft_type VARCHAR(50),
    stops INT,
    route_hash VARCHAR(64), -- For quick route matching
    INDEX idx_route_date (source, destination, departure_date),
    INDEX idx_price_range (base_price, available_seats),
    INDEX idx_airline_route (airline, source, destination),
    INDEX idx_departure_time (departure_date, departure_time)
);

-- Price history for trends and analytics
CREATE TABLE price_history (
    id BIGINT PRIMARY KEY,
    route_hash VARCHAR(64),
    search_date DATE,
    min_price DECIMAL(10,2),
    avg_price DECIMAL(10,2),
    max_price DECIMAL(10,2),
    demand_score FLOAT
);
```

### 5. Caching Architecture:
```java
// Multi-layer caching strategy
@Cacheable(value = "popular-routes", key = "#source + '-' + #destination")
@Cacheable(value = "price-data", key = "#routeHash", unless = "#result.isEmpty()")
@Cacheable(value = "flight-schedules", key = "#date + '-' + #route")
```

## REST API Design (Compatible with Booking Service):

### Primary Search Endpoint:
```http
GET /api/v1/flights/search
```
**Parameters**: EXACT same as Booking Service
**Response**: EXACT same FlightSearchResult[] format

### Enhanced Search Endpoints:
```http
GET /api/v1/flights/search/flexible       # Flexible date search
GET /api/v1/flights/search/multi-city     # Multi-destination search  
GET /api/v1/flights/airports/suggest      # Airport auto-complete
GET /api/v1/flights/routes/popular        # Popular routes
GET /api/v1/flights/price-alerts          # Price trend data
```

## Integration Points with Booking Service:

### 1. Search Result Caching:
- Cache search results with UUIDs for 30 minutes
- Booking Service retrieves cached results using UUID
- Handle cache misses gracefully

### 2. Real-time Seat Availability:
- Provide webhook/message queue for seat updates
- Update availability in real-time when bookings occur
- Sync with Booking Service Redis counters

### 3. Pricing Consistency:
- Use SAME pricing strategies (Dynamic/Fixed)
- Maintain price calculation consistency
- Share pricing multipliers and rules

## Performance Requirements:

### Response Times:
- **Simple Search** (direct flights): < 200ms
- **Complex Search** (multi-hop, filters): < 500ms
- **Auto-complete**: < 100ms
- **Popular Routes**: < 50ms (cached)

### Throughput:
- Handle 10,000+ concurrent searches
- Support 1M+ searches per hour
- Scale horizontally with load balancing

### Availability:
- 99.9% uptime SLA
- Graceful degradation during high load
- Circuit breakers for downstream services

## Indian Aviation Context:
- **Same Airport Data**: DEL, BOM, BLR, CCU, MAA, HYD, COK, etc.
- **Same Airlines**: Air India, IndiGo, Vistara, SpiceJet, Akasa Air, GoFirst
- **Same Pricing Model**: ₹4,500-12,500 per route with realistic variations
- **Peak Hour Handling**: Rush hour searches (6-9 AM, 6-9 PM)
- **Festival Season Support**: Diwali, Holi, summer vacation surge handling

## Search Analytics & Intelligence:

### User Behavior Tracking:
- Search frequency by route
- Price sensitivity analysis
- Booking conversion rates
- Popular search times

### Dynamic Recommendations:
- "Travelers also searched for..."
- "Similar routes with better prices"
- "Flexible dates save ₹X"
- "Price dropped since your last search"

## Implementation Specifications:

### 1. Service Architecture:
```java
@RestController
@RequestMapping("/api/v1/flights")
public class FlightSearchController {
    // EXACT same endpoint signature as Booking Service
    @GetMapping("/search")
    public ResponseEntity<List<FlightSearchResult>> searchFlights(...)
}

@Service 
public class FlightSearchService {
    // High-performance search with caching
    // Elasticsearch integration
    // Multi-hop route calculation
    // Price optimization algorithms
}
```

### 2. Database Configuration:
- **Read Replicas**: Multiple read-only replicas for search queries
- **Connection Pooling**: Large pool size for concurrent reads
- **Query Optimization**: Proper indexing strategy
- **Partitioning**: Date-based partitioning for historical data

### 3. Error Handling & Resilience:
- Circuit breaker pattern for downstream services
- Fallback to cached results when search fails
- Graceful degradation with basic search results
- Proper timeout handling (5s max per search)

## Quality & Documentation Standards:
1. **Performance Testing**: Load testing with JMeter/Gatling
2. **API Documentation**: Same OpenAPI standards as Booking Service  
3. **Monitoring**: Response time, throughput, error rate dashboards
4. **Caching Metrics**: Hit rates, eviction rates, performance gains
5. **Search Analytics**: Popular routes, conversion funnels

## Integration Testing:
- **Compatibility Tests**: Ensure exact DTO compatibility with Booking Service
- **Performance Tests**: Meet response time requirements under load  
- **Cache Consistency**: Verify cache invalidation and updates
- **Multi-service Flow**: End-to-end search → book → confirm flow

## Deployment & Scaling:
- **Containerized**: Docker with Kubernetes orchestration
- **Auto-scaling**: CPU/memory-based horizontal scaling
- **Database Scaling**: Read replica scaling based on load
- **CDN Integration**: Static data caching at edge locations

Success Criteria:
- 100% API compatibility with existing Booking Service
- Sub-200ms response time for 95% of searches
- Handle 10x current search load
- Maintain data consistency across services
- Zero-downtime deployments
```

### **Quick Compatibility Checklist:**

```
CRITICAL: Ensure these match exactly with Booking Service:

✅ FlightSearchResult DTO structure (every field, every data type)
✅ Search endpoint URL: `/api/v1/flights/search` 
✅ Request parameters (source, destination, time, numberOfSeats, etc.)
✅ Response format and HTTP status codes
✅ Error response formats
✅ UUID generation for caching compatibility
✅ Price calculation consistency
✅ Indian airport codes and airline names
✅ Date/time format handling (ISO format)
✅ Seat class enum values (ECONOMY, BUSINESS, FIRST, PREMIUM_ECONOMY)
```

## 🔗 Service Integration Strategy

When both services are ready, they'll integrate like this:

```
┌─────────────────┐    ┌─────────────────┐
│  Search Service │    │ Booking Service │
│                 │    │                 │
│ 1. Search Flights│    │ 1. Get Cached   │
│ 2. Cache Results │◄──►│    Search       │
│ 3. Return UUID   │    │ 2. Create Booking│
│ 4. Real-time     │    │ 3. Lock Seats   │
│    Updates       │    │ 4. Process      │
└─────────────────┘    └─────────────────┘
```

This approach gives you:
- **Independent Scaling**: Search Service can handle 10x more load
- **Performance Optimization**: Search-specific caching and optimization
- **Feature Specialization**: Advanced search features without affecting booking
- **Fault Isolation**: Search downtime doesn't affect existing bookings
- **Technology Flexibility**: Different databases/technologies per service

Would you like me to also create the specific service integration configuration and API contracts?
