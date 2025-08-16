#!/bin/bash

# Flight Booking Service Database Setup Script
# This script sets up the MySQL database with schema and sample data

echo "🚀 Setting up Flight Booking Service Database..."

# Database configuration
DB_NAME="flight_booking"
DB_USER="booking_user"
DB_PASSWORD="booking_password"
DB_HOST="localhost"
DB_PORT="3306"

echo "📋 Database Configuration:"
echo "   Host: $DB_HOST:$DB_PORT"
echo "   Database: $DB_NAME"
echo "   User: $DB_USER"
echo ""

# Check if MySQL is running
if ! command -v mysql &> /dev/null; then
    echo "❌ MySQL is not installed or not in PATH"
    echo "   Please install MySQL first:"
    echo "   - macOS: brew install mysql"
    echo "   - Ubuntu: sudo apt-get install mysql-server"
    exit 1
fi

echo "✅ MySQL found, checking connection..."

# Test MySQL connection
if ! mysql -u root -p -e "SELECT 1;" &> /dev/null; then
    echo "❌ Cannot connect to MySQL as root"
    echo "   Please ensure MySQL is running and you have root access"
    exit 1
fi

echo "✅ MySQL connection successful"

echo "🔧 Creating database and user..."

# Create database and user (will prompt for root password)
mysql -u root -p << EOF
-- Create database
CREATE DATABASE IF NOT EXISTS \`$DB_NAME\` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Create user (drop if exists to avoid errors)
DROP USER IF EXISTS '$DB_USER'@'localhost';
CREATE USER '$DB_USER'@'localhost' IDENTIFIED BY '$DB_PASSWORD';

-- Grant privileges
GRANT ALL PRIVILEGES ON \`$DB_NAME\`.* TO '$DB_USER'@'localhost';
FLUSH PRIVILEGES;

-- Show created database
SHOW DATABASES LIKE '$DB_NAME';
EOF

if [ $? -eq 0 ]; then
    echo "✅ Database and user created successfully"
else
    echo "❌ Failed to create database and user"
    exit 1
fi

echo "📊 Loading database schema..."

# Load schema
mysql -u $DB_USER -p$DB_PASSWORD $DB_NAME < database/schema.sql

if [ $? -eq 0 ]; then
    echo "✅ Database schema loaded successfully"
else
    echo "❌ Failed to load database schema"
    exit 1
fi

echo "🛫 Loading sample flight data..."

# Load sample data
mysql -u $DB_USER -p$DB_PASSWORD $DB_NAME < database/sample_data.sql

if [ $? -eq 0 ]; then
    echo "✅ Sample data loaded successfully"
else
    echo "❌ Failed to load sample data"
    exit 1
fi

echo "📈 Database setup summary:"

# Show summary
mysql -u $DB_USER -p$DB_PASSWORD $DB_NAME << EOF
SELECT 'Flights' as Entity, COUNT(*) as Count FROM flights
UNION ALL
SELECT 'Schedules', COUNT(*) FROM schedules
UNION ALL
SELECT 'Seats', COUNT(*) FROM seats
UNION ALL
SELECT 'Sample Bookings', COUNT(*) FROM bookings;

SELECT '📋 Available Routes:' as Info;
SELECT DISTINCT CONCAT(source, ' → ', destination) as Routes
FROM schedules
ORDER BY source, destination;

SELECT '✈️  Available Airlines:' as Info;
SELECT DISTINCT airline, COUNT(*) as Flights
FROM flights
GROUP BY airline
ORDER BY airline;
EOF

echo ""
echo "🎉 Database setup completed successfully!"
echo ""
echo "📝 Next steps:"
echo "   1. Update application.properties with these credentials:"
echo "      spring.datasource.username=$DB_USER"
echo "      spring.datasource.password=$DB_PASSWORD"
echo "   2. Start the Spring Boot application: mvn spring-boot:run"
echo "   3. Test the API: curl http://localhost:8080/api/v1/flights/search?source=DEL&destination=BOM&time=2025-08-20T06:00:00"
echo ""
echo "🔍 Useful queries:"
echo "   - View flights: SELECT * FROM flight_schedule_view;"
echo "   - Check seats: SELECT * FROM seat_availability_view;"
echo "   - View bookings: SELECT * FROM booking_summary_view;"
