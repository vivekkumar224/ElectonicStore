FROM eclipse-temurin:17-jre-jammy

# Set working directory
WORKDIR /app

# Copy jar
COPY target/*.jar /app/app.jar

# Create required directories
RUN mkdir -p /app/images/users \
    && mkdir -p /app/images/categories \
    && mkdir -p /app/images/products

# Expose port and run
EXPOSE 9090
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
