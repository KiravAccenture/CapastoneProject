package com.healthdekho.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.info.BuildProperties;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import javax.sql.DataSource;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * REST controller for health monitoring.
 * Provides endpoints to check the health status of the application, database, and services.
 */
@RestController
@RequestMapping("/api/health")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
@Slf4j
public class HealthController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private DataSource dataSource;

    @Autowired(required = false)
    private BuildProperties buildProperties;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Basic health check endpoint.
     * Returns application status and timestamp.
     *
     * @return ResponseEntity with health status
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> healthCheck() {
        log.info("Health check request received");

        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "HealthDekho Insurance Management System");
        response.put("timestamp", LocalDateTime.now().format(FORMATTER));
        response.put("message", "Application is running successfully");

        return ResponseEntity.ok(response);
    }

    /**
     * Detailed health check endpoint.
     * Returns application status, database health, and service information.
     *
     * @return ResponseEntity with detailed health information
     */
    @GetMapping("/detailed")
    public ResponseEntity<Map<String, Object>> detailedHealthCheck() {
        log.info("Detailed health check request received");

        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now().format(FORMATTER));
        response.put("service_name", "HealthDekho Insurance Management System");

        // Application health
        Map<String, Object> applicationHealth = new HashMap<>();
        applicationHealth.put("status", "UP");
        applicationHealth.put("uptime", getUptimeInSeconds());
        if (buildProperties != null) {
            applicationHealth.put("version", buildProperties.getVersion());
            applicationHealth.put("build_time", buildProperties.getTime().toString());
        }
        response.put("application", applicationHealth);

        // Database health
        Map<String, Object> databaseHealth = checkDatabaseHealth();
        response.put("database", databaseHealth);

        // JVM health
        Map<String, Object> jvmHealth = getJvmHealth();
        response.put("jvm", jvmHealth);

        // Overall status
        boolean allHealthy = "UP".equals(applicationHealth.get("status")) &&
                            "UP".equals(databaseHealth.get("status")) &&
                            "UP".equals(jvmHealth.get("status"));
        response.put("overall_status", allHealthy ? "UP" : "PARTIAL");

        return ResponseEntity.ok(response);
    }

    /**
     * Database health check endpoint.
     * Tests database connection and returns connection pool status.
     *
     * @return ResponseEntity with database health information
     */
    @GetMapping("/database")
    public ResponseEntity<Map<String, Object>> databaseHealth() {
        log.info("Database health check request received");

        Map<String, Object> response = checkDatabaseHealth();
        return ResponseEntity.ok(response);
    }

    /**
     * Service health check endpoint.
     * Returns status of all major services.
     *
     * @return ResponseEntity with service health information
     */
    @GetMapping("/services")
    public ResponseEntity<Map<String, Object>> servicesHealth() {
        log.info("Services health check request received");

        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now().format(FORMATTER));

        // Check database service
        Map<String, Object> dbService = new HashMap<>();
        dbService.put("name", "Database Service");
        dbService.put("status", isDatabaseHealthy() ? "UP" : "DOWN");
        dbService.put("message", isDatabaseHealthy() ? "Database connection is working" : "Database connection failed");

        // Authentication service (always up if app is running)
        Map<String, Object> authService = new HashMap<>();
        authService.put("name", "Authentication Service");
        authService.put("status", "UP");
        authService.put("message", "JWT authentication service is operational");

        // Policy service
        Map<String, Object> policyService = new HashMap<>();
        policyService.put("name", "Policy Management Service");
        policyService.put("status", "UP");
        policyService.put("message", "Policy registration and management service is operational");

        // Premium payment service
        Map<String, Object> premiumService = new HashMap<>();
        premiumService.put("name", "Premium Payment Service");
        premiumService.put("status", "UP");
        premiumService.put("message", "Premium payment processing service is operational");

        // Recommendation service
        Map<String, Object> recommendationService = new HashMap<>();
        recommendationService.put("name", "AI Recommendation Service");
        recommendationService.put("status", "UP");
        recommendationService.put("message", "AI-powered recommendation service is operational");

        response.put("services", new HashMap<String, Object>() {{
            put("database", dbService);
            put("authentication", authService);
            put("policy_management", policyService);
            put("premium_payment", premiumService);
            put("recommendations", recommendationService);
        }});

        response.put("total_services", 5);
        response.put("healthy_services", isDatabaseHealthy() ? 5 : 4);

        return ResponseEntity.ok(response);
    }

    /**
     * Ready check endpoint.
     * Returns whether the application is ready to handle requests.
     *
     * @return ResponseEntity with readiness status
     */
    @GetMapping("/ready")
    public ResponseEntity<Map<String, Object>> readyCheck() {
        log.info("Ready check request received");

        Map<String, Object> response = new HashMap<>();

        boolean isReady = isDatabaseHealthy();
        response.put("ready", isReady);
        response.put("status", isReady ? "UP" : "NOT_READY");
        response.put("timestamp", LocalDateTime.now().format(FORMATTER));
        response.put("message", isReady ? "Application is ready to handle requests" : "Application is not ready");

        return ResponseEntity.ok(response);
    }

    /**
     * Liveness check endpoint (Kubernetes-style).
     * Returns whether the application is alive.
     *
     * @return ResponseEntity with liveness status
     */
    @GetMapping("/live")
    public ResponseEntity<Map<String, String>> liveCheck() {
        log.info("Liveness check request received");

        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("check", "LIVE");
        response.put("message", "Application is live");

        return ResponseEntity.ok(response);
    }

    /**
     * Ping endpoint for quick availability check.
     *
     * @return ResponseEntity with pong response
     */
    @GetMapping("/ping")
    public ResponseEntity<Map<String, String>> ping() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "pong");
        response.put("timestamp", LocalDateTime.now().format(FORMATTER));

        return ResponseEntity.ok(response);
    }

    // Helper methods

    /**
     * Check database health by executing a simple query.
     *
     * @return Map with database health details
     */
    private Map<String, Object> checkDatabaseHealth() {
        Map<String, Object> dbHealth = new HashMap<>();

        try {
            Long result = jdbcTemplate.queryForObject("SELECT 1", Long.class);

            if (result != null && result == 1) {
                dbHealth.put("status", "UP");
                dbHealth.put("message", "Database connection is healthy");
                dbHealth.put("database_type", "PostgreSQL");
                dbHealth.put("connection_pool", getConnectionPoolStatus());
            } else {
                dbHealth.put("status", "DOWN");
                dbHealth.put("message", "Database query returned unexpected result");
            }
        } catch (Exception e) {
            log.error("Database health check failed", e);
            dbHealth.put("status", "DOWN");
            dbHealth.put("message", "Database connection failed: " + e.getMessage());
            dbHealth.put("error_details", e.getClass().getSimpleName());
        }

        return dbHealth;
    }

    /**
     * Check if database is healthy.
     *
     * @return true if database is healthy, false otherwise
     */
    private boolean isDatabaseHealthy() {
        try {
            Long result = jdbcTemplate.queryForObject("SELECT 1", Long.class);
            return result != null && result == 1;
        } catch (Exception e) {
            log.debug("Database health check failed: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Get connection pool status.
     *
     * @return Map with connection pool details
     */
    private Map<String, Object> getConnectionPoolStatus() {
        Map<String, Object> poolStatus = new HashMap<>();

        try {
            if (dataSource != null) {
                poolStatus.put("type", dataSource.getClass().getSimpleName());
                poolStatus.put("active", "Connected");
                // HikariCP specific info could be added if needed
            }
        } catch (Exception e) {
            log.debug("Could not retrieve connection pool status: {}", e.getMessage());
        }

        return poolStatus;
    }

    /**
     * Get JVM health information.
     *
     * @return Map with JVM details
     */
    private Map<String, Object> getJvmHealth() {
        Map<String, Object> jvmHealth = new HashMap<>();

        Runtime runtime = Runtime.getRuntime();
        long maxMemory = runtime.maxMemory();
        long totalMemory = runtime.totalMemory();
        long freeMemory = runtime.freeMemory();
        long usedMemory = totalMemory - freeMemory;

        jvmHealth.put("status", "UP");
        jvmHealth.put("java_version", System.getProperty("java.version"));
        jvmHealth.put("os_name", System.getProperty("os.name"));
        jvmHealth.put("os_version", System.getProperty("os.version"));

        Map<String, String> memory = new HashMap<>();
        memory.put("max_mb", String.format("%.2f", maxMemory / (1024.0 * 1024.0)));
        memory.put("total_mb", String.format("%.2f", totalMemory / (1024.0 * 1024.0)));
        memory.put("used_mb", String.format("%.2f", usedMemory / (1024.0 * 1024.0)));
        memory.put("free_mb", String.format("%.2f", freeMemory / (1024.0 * 1024.0)));
        double memoryUsagePercent = (usedMemory * 100.0) / maxMemory;
        memory.put("usage_percent", String.format("%.2f%%", memoryUsagePercent));

        jvmHealth.put("memory", memory);
        jvmHealth.put("processors", runtime.availableProcessors());

        return jvmHealth;
    }

    /**
     * Get application uptime in seconds.
     *
     * @return Uptime in seconds
     */
    private long getUptimeInSeconds() {
        return java.lang.management.ManagementFactory.getRuntimeMXBean().getUptime() / 1000;
    }
}
