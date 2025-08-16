# Flight Booking Service

A comprehensive enterprise-grade flight booking system built with Spring Boot, featuring Redis distributed locking, multi-hop flight support, dynamic pricing, and automatic seat allocation.

## 🚀 Features

### Core Functionality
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
- **REST API**: Comprehensive RESTful endpoints with proper HTTP status codes
- **Audit Logging**: Complete operation logging for monitoring and debugging

## 🏗 Architecture & Design Patterns

### Design Patterns Implemented
1. **Strategy Pattern**: Dynamic vs Fixed pricing strategies
2. **Decorator Pattern**: Booking addons (meals, luggage, priority boarding)
3. **Repository Pattern**: Clean data access layer abstraction
4. **Service Layer Pattern**: Business logic separation and encapsulation

### Technology Stack
- **Framework**: Spring Boot 3.5.4
- **Database**: MySQL 8.0+ with JPA/Hibernate
- **Cache & Locking**: Redis with Redisson client
- **Build Tool**: Maven 3.8+
- **Java Version**: JDK 17+
- **Documentation**: Lombok for boilerplate reduction

## 📋 Prerequisites

- Java 17 or higher
- Maven 3.8+
- MySQL 8.0+
- Redis 6.0+
- IDE with Lombok plugin (IntelliJ IDEA, Eclipse, VS Code)

## 🛠 Installation & Setup

### 1. Clone the Repository
```bash
git clone <repository-url>
cd booking
```

### 2. Database Setup
```sql
-- Create MySQL database
CREATE DATABASE flight_booking;
CREATE USER 'booking_user'@'localhost' IDENTIFIED BY 'booking_password';
GRANT ALL PRIVILEGES ON flight_booking.* TO 'booking_user'@'localhost';
FLUSH PRIVILEGES;
```

### 3. Redis Setup
```bash
# Install and start Redis
brew install redis  # macOS
sudo apt-get install redis-server  # Ubuntu
systemctl start redis  # Linux
redis-server  # Direct start
```

### 4. Configure Application Properties
Update `src/main/resources/application.properties`:
```properties
# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/flight_booking
spring.datasource.username=booking_user
spring.datasource.password=booking_password

# Redis Configuration
spring.redis.host=localhost
spring.redis.port=6379

# Server Configuration
server.port=8080
```

### 5. Build and Run
```bash
# Build the project
mvn clean compile

# Run the application
mvn spring-boot:run

# Or build JAR and run
mvn clean package
java -jar target/booking-0.0.1-SNAPSHOT.jar
```

## 📚 API Documentation

### Base URL
```
http://localhost:8080/api/v1
```

### Flight Search
```http
GET /flights/search
```

**Parameters:**
- `source` (required): Departure airport/city code
- `destination` (required): Arrival airport/city code  
- `time` (required): Departure date-time (ISO format)
- `numberOfSeats` (optional, default=1): Number of passengers
- `sortByPrice` (optional): Sort by price (true) or departure time (false)
- `maxHops` (optional): Maximum connecting flights allowed
- `seatClass` (optional): ECONOMY, BUSINESS, FIRST

**Example:**
```bash
curl "http://localhost:8080/api/v1/flights/search?source=DEL&destination=BLR&time=2025-12-25T10:00:00&numberOfSeats=2&sortByPrice=true"
```

**Response:**
```json
[
  {
    "uuid": "123e4567-e89b-12d3-a456-426614174000",
    "flightNumber": "AI101",
    "airline": "Air India",
    "departureTime": "2025-12-25T10:00:00",
    "arrivalTime": "2025-12-25T12:30:00",
    "price": 15000.0,
    "numberOfHops": 0,
    "schedules": [
      {
        "scheduleId": 1,
        "source": "DEL",
        "destination": "BLR",
        "departureTime": "2025-12-25T10:00:00",
        "arrivalTime": "2025-12-25T12:30:00",
        "availableSeats": 45
      }
    ]
  }
]
```

### Create Booking
```http
POST /bookings
```

**Request Body:**
```json
{
  "flightSearchUuid": "123e4567-e89b-12d3-a456-426614174000",
  "userId": "user123",
  "selectedSeatIds": [101, 102],
  "addons": [
    {
      "addonType": "EXTRA_LUGGAGE",
      "description": "Additional 15kg baggage"
    },
    {
      "addonType": "MEAL",
      "description": "Vegetarian meal"
    }
  ],
  "paymentMethod": "CREDIT_CARD",
  "paymentAttributes": {
    "cardNumber": "4111111111111111",
    "expiryMonth": "12",
    "expiryYear": "2025",
    "cvv": "123",
    "cardHolderName": "John Doe"
  }
}
```

**Response:**
```json
{
  "pnr": "PNR172350123456789",
  "bookingUuid": "987fcdeb-51a2-4567-8901-123456789abc",
  "status": "PENDING",
  "totalPrice": 15075.0,
  "seats": [
    {
      "seatNumber": "12A",
      "seatClass": "ECONOMY",
      "passengerName": "John Doe"
    },
    {
      "seatNumber": "12B", 
      "seatClass": "ECONOMY",
      "passengerName": "Jane Doe"
    }
  ]
}
```

### Confirm Booking
```http
POST /bookings/{bookingUuid}/confirm
```

### Cancel Booking
```http
POST /bookings/{bookingUuid}/cancel
```

### Get Booking Details
```http
GET /bookings/{bookingUuid}
```

## 🔧 Configuration

### Redis Distributed Locking
The system uses Redis for preventing overbooking scenarios:

```java
// Seat locking configuration
LOCK_WAIT_TIME = 10 seconds    // Maximum wait for lock acquisition
LOCK_LEASE_TIME = 600 seconds  // Automatic lock release (10 minutes)
```

### Booking Expiration
- **Default Expiration**: 10 minutes from booking creation
- **Automatic Cleanup**: Scheduled task runs every minute
- **Seat Release**: Automatic seat inventory restoration on expiration

### Pricing Configuration
Switch between pricing strategies:

```properties
# Use dynamic pricing (default)
booking.pricing.strategy=dynamicPricing

# Use fixed pricing
booking.pricing.strategy=fixedPricing
```

## 🏃‍♂️ Usage Examples

### Complete Booking Flow

1. **Search for flights:**
```bash
curl "http://localhost:8080/api/v1/flights/search?source=DEL&destination=BLR&time=2025-12-25T10:00:00&numberOfSeats=2"
```

2. **Create booking (copy UUID from search response):**
```bash
curl -X POST http://localhost:8080/api/v1/bookings \
  -H "Content-Type: application/json" \
  -d '{
    "flightSearchUuid": "123e4567-e89b-12d3-a456-426614174000",
    "userId": "user123",
    "addons": [
      {"addonType": "MEAL", "description": "Vegetarian"}
    ],
    "paymentMethod": "CREDIT_CARD"
  }'
```

3. **Confirm booking (copy bookingUuid from create response):**
```bash
curl -X POST http://localhost:8080/api/v1/bookings/987fcdeb-51a2-4567-8901-123456789abc/confirm
```

### Multi-hop Flight Example

For connecting flights (DEL → KOL → BLR):
```bash
curl "http://localhost:8080/api/v1/flights/search?source=DEL&destination=BLR&time=2025-12-25T06:00:00&maxHops=2"
```

## 🧪 Testing

### Unit Tests
```bash
mvn test
```

### Integration Tests
```bash
mvn integration-test
```

### Manual Testing with Curl
Use the provided curl examples above for manual API testing.

## 📊 Monitoring & Logging

### Application Logs
```bash
# View application logs
tail -f logs/booking-service.log

# Debug level logging
java -jar target/booking-0.0.1-SNAPSHOT.jar --logging.level.com.example.flight.booking=DEBUG
```

### Redis Monitoring
```bash
# Monitor Redis operations
redis-cli monitor

# Check seat counters
redis-cli get available_seats_1
```

### Database Monitoring
```sql
-- Check booking status distribution
SELECT status, COUNT(*) FROM bookings GROUP BY status;

-- Monitor seat availability
SELECT f.flight_number, COUNT(s.id) as total_seats, 
       SUM(CASE WHEN s.is_available = true THEN 1 ELSE 0 END) as available_seats
FROM flights f JOIN seats s ON f.id = s.flight_id 
GROUP BY f.id, f.flight_number;
```

## 🚀 Deployment

### Production Configuration
```properties
# Production database
spring.datasource.url=jdbc:mysql://prod-db:3306/flight_booking
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}

# Redis cluster
spring.redis.cluster.nodes=redis1:6379,redis2:6379,redis3:6379

# Security
server.ssl.enabled=true
server.ssl.key-store=classpath:keystore.p12
```

### Docker Deployment
```dockerfile
FROM openjdk:17-jre-slim
COPY target/booking-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

```bash
# Build and run with Docker
docker build -t flight-booking-service .
docker run -p 8080:8080 flight-booking-service
```

## 🔧 Troubleshooting

### Common Issues

1. **Booking Expiration Issues**
   - Check Redis connectivity
   - Verify scheduled tasks are running
   - Monitor booking expiration logs

2. **Seat Locking Problems**
   - Ensure Redis is running and accessible
   - Check lock timeout configurations
   - Monitor distributed lock acquisition

3. **Database Connection Issues**
   - Verify MySQL is running
   - Check connection pool settings
   - Validate database credentials

### Debug Commands
```bash
# Check application health
curl http://localhost:8080/actuator/health

# View active profiles
curl http://localhost:8080/actuator/env

# Monitor metrics
curl http://localhost:8080/actuator/metrics
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

### Code Standards
- Follow Java coding conventions
- Add comprehensive JavaDoc comments
- Include unit tests for new features
- Update README for new functionality

## 📄 License

This project is licensed under the MIT License - see the [LICENSE.md](LICENSE.md) file for details.

## 📞 Support

For support and questions:
- Create an issue in the repository
- Contact the development team
- Check the troubleshooting section above

## 🚦 Project Status

- ✅ Core booking functionality
- ✅ Redis distributed locking
- ✅ Multi-hop flight support
- ✅ Dynamic pricing
- ✅ REST API endpoints
- ✅ Comprehensive documentation
- 🚧 Integration tests (in progress)
- 🚧 Performance optimization (planned)
- 🚧 Monitoring dashboard (planned)

---

**Built with ❤️ by the Flight Booking System Team**
