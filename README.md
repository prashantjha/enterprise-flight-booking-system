# Flight Booking Service

A comprehensive enterprise-grade flight booking system built with Spring Boot, featuring Redis distributed locking for preventing overbooking, multi-hop flight support, dynamic pricing, and automatic seat allocation. This service focuses exclusively on booking operations, with flight search functionality handled by a separate dedicated service.

## 🚀 Features

### Core Booking Functionality
- **Direct Booking**: Create bookings with complete flight information provided upfront
- **Seat Management**: Automatic assignment or manual seat selection with distributed locking
- **Overbooking Prevention**: Redis-based distributed locks prevent extra seat booking across multiple instances
- **Multi-hop Flights**: Support for connecting flights with multiple flight legs
- **Dynamic Pricing**: Real-time demand-based pricing with Strategy pattern
- **Enhanced Passenger Data**: Comprehensive passenger information including passport details
- **Addon Services**: Extra luggage, meals, priority boarding using Decorator pattern

### Enterprise Features
- **Redis Distributed Locking**: Prevents overbooking and extra seat allocation in multi-instance deployments
- **Atomic Seat Allocation**: Thread-safe seat booking with automatic rollback on failure
- **Automatic Expiration**: 10-minute booking timeout with automatic seat release
- **Concurrent Safety**: Thread-safe operations with atomic booking counters
- **Transaction Management**: ACID compliance for all booking operations
- **REST API**: Comprehensive RESTful endpoints with proper HTTP status codes
- **Audit Logging**: Complete operation logging for monitoring and debugging
- **Self-contained**: No external dependencies for flight data validation

## 🔒 Distributed Locking Mechanism

### Preventing Overbooking
The system implements a sophisticated distributed locking mechanism to prevent extra seat booking:

1. **Seat Lock Acquisition**: Before creating any booking, the system acquires distributed locks on the required seats
2. **Multi-Instance Safety**: Locks work across multiple application instances using Redis
3. **Automatic Rollback**: If any seat cannot be locked, all previously acquired locks are released
4. **Timeout Protection**: Seat locks automatically expire to prevent deadlocks
5. **Concurrent Booking Prevention**: Multiple users cannot book the same seat simultaneously

### Lock Flow Example
```
User A requests Seat 12A → Lock Acquired ✅
User B requests Seat 12A → Lock Denied ❌ (Seat already locked)
User A completes booking → Seat permanently allocated
User A abandons booking → Lock expires → Seat becomes available
```

### Technical Implementation
- **Lock Provider**: Redis with Redisson client
- **Lock Timeout**: 30 seconds (configurable)
- **Automatic Release**: On booking confirmation, cancellation, or expiration
- **Multi-Seat Support**: Atomic locking of multiple seats for group bookings

## 🏗 Architecture & Design Patterns

### Design Patterns Implemented
1. **Strategy Pattern**: Dynamic vs Fixed pricing strategies
2. **Decorator Pattern**: Booking addons (meals, luggage, priority boarding)
3. **Repository Pattern**: Clean data access layer abstraction
4. **Service Layer Pattern**: Business logic separation and encapsulation

### Technology Stack
- **Framework**: Spring Boot 3.5.4
- **Database**: MySQL 8.0+ with JPA/Hibernate
- **Cache & Locking**: Redis with Redisson client for distributed operations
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

-- Initialize schema
mysql -u booking_user -p flight_booking < database/schema.sql
mysql -u booking_user -p flight_booking < database/sample_data.sql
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
spring.jpa.hibernate.ddl-auto=validate

# Redis Configuration
spring.redis.host=localhost
spring.redis.port=6379

# Server Configuration
server.port=8080

# Booking Configuration
booking.expiration.minutes=10
booking.lock.timeout.seconds=30
```

### 5. Build and Run
```bash
# Build the project
mvn clean compile

# Run tests
mvn test

# Run the application
mvn spring-boot:run

# Or build JAR and run
mvn clean package
java -jar target/booking-0.0.1-SNAPSHOT.jar
```

## 📚 API Documentation

### Booking Endpoints

#### Create Booking
```http
POST /api/v1/bookings
Content-Type: application/json

{
  "flightNumber": "AI101",
  "airline": "Air India",
  "source": "DEL",
  "destination": "BLR",
  "departureTime": "2024-12-25T10:00:00",
  "arrivalTime": "2024-12-25T12:30:00",
  "seatClass": "ECONOMY",
  "basePrice": 5000.0,
  "numberOfSeats": 2,
  "flightLegs": [
    {
      "flightNumber": "AI101",
      "airline": "Air India",
      "source": "DEL",
      "destination": "BLR",
      "departureTime": "2024-12-25T10:00:00",
      "arrivalTime": "2024-12-25T12:30:00",
      "availableSeats": 150
    }
  ],
  "userId": "user123",
  "passengers": [
    {
      "firstName": "John",
      "lastName": "Doe",
      "email": "john.doe@email.com",
      "phone": "+91-9876543210",
      "dateOfBirth": "1990-01-15",
      "gender": "MALE",
      "passportNumber": "A12345678"
    }
  ],
  "selectedSeatIds": [101, 102],
  "addons": [
    {
      "addonType": "EXTRA_LUGGAGE",
      "description": "Additional 20kg baggage",
      "price": 1500.0
    }
  ],
  "paymentMethod": "CREDIT_CARD",
  "paymentAttributes": {
    "cardNumber": "1234-5678-9012-3456",
    "expiryMonth": "12",
    "expiryYear": "2025",
    "cvv": "123",
    "cardHolderName": "John Doe"
  }
}
```

#### Get Booking Details
```http
GET /api/v1/bookings/{bookingUuid}
```

#### Confirm Booking
```http
POST /api/v1/bookings/{bookingUuid}/confirm
```

#### Cancel Booking
```http
POST /api/v1/bookings/{bookingUuid}/cancel
```

### Response Format
```json
{
  "pnr": "PNR1703567890123",
  "bookingUuid": "550e8400-e29b-41d4-a716-446655440000",
  "status": "PENDING",
  "totalPrice": 11500.0,
  "schedules": [
    {
      "source": "DEL",
      "destination": "BLR",
      "departureTime": "2024-12-25T10:00:00",
      "arrivalTime": "2024-12-25T12:30:00"
    }
  ],
  "seats": [
    {
      "seatNumber": "12A",
      "seatClass": "ECONOMY",
      "passengerName": "John Doe"
    }
  ],
  "addons": [
    {
      "type": "EXTRA_LUGGAGE",
      "description": "Additional 20kg baggage",
      "price": 1500.0
    }
  ]
}
```
