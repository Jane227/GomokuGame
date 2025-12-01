#!/bin/bash

echo "========================================="
echo "H2 Database Simple Test"
echo "========================================="
echo ""

# Find H2 jar
H2_JAR=$(find ~/.m2 -name "h2-2.2.224.jar" 2>/dev/null | head -1)

if [ -z "$H2_JAR" ]; then
    echo "❌ H2 jar not found. Please run: mvn dependency:resolve"
    exit 1
fi

echo "✅ H2 Database jar found: $H2_JAR"
echo ""
echo "Starting H2 Console..."
echo ""
echo "📊 Access the console at: http://localhost:8082"
echo ""
echo "Use these login details:"
echo "  JDBC URL: jdbc:h2:./data/boardgame"
echo "  User:     sa"
echo "  Password: (leave empty)"
echo ""
echo "Press Ctrl+C to stop..."
echo ""

java -cp "$H2_JAR" org.h2.tools.Server -web -webPort 8082
