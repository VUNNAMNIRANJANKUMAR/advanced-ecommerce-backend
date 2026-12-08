package com.ecommerce.config;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import java.lang.management.ManagementFactory;
import java.math.BigDecimal;
import java.util.Arrays;

import javax.sql.DataSource;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringBootVersion;
import org.springframework.core.SpringVersion;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import com.ecommerce.dto.AnalyticsResponse;
import com.ecommerce.service.AnalyticsService;

@Component
public class StartupReport implements ApplicationRunner {

    private final AnalyticsService analyticsService;
    private final Environment environment;
    private final DataSource dataSource;

    public StartupReport(
            AnalyticsService analyticsService,
            Environment environment,
            DataSource dataSource) {
        this.analyticsService = analyticsService;
        this.environment = environment;
        this.dataSource = dataSource;
    }

    @Override
    public void run(ApplicationArguments args) {

        System.out.println();
        System.out.println("======================================================");
        System.out.println("       SPRING BOOT E-COMMERCE BACKEND");
        System.out.println("======================================================");

        System.out.println("\nAPPLICATION STATUS:");
        System.out.println("Status: RUNNING");
        System.out.println("Spring Boot Version: " + SpringBootVersion.getVersion());
        System.out.println("Spring Framework Version: " + SpringVersion.getVersion());
        System.out.println("Java Version: " + System.getProperty("java.version"));
        System.out.println("Active Profiles: " +
                Arrays.toString(environment.getActiveProfiles()));

        printDatabaseDetails();

        System.out.println("\nSYSTEM STATISTICS:");

        try {
            AnalyticsResponse stats = analyticsService.getOverview();

            System.out.println("Total Users: " + stats.totalUsers());
            System.out.println("Total Products: " + stats.totalProducts());
            System.out.println("Active Products: " + stats.activeProducts());
            System.out.println("Total Orders: " + stats.totalOrders());
            System.out.println("Pending Orders: " + stats.pendingOrders());

            BigDecimal revenue = stats.totalRevenue() == null
                    ? BigDecimal.ZERO
                    : stats.totalRevenue();

            System.out.println("Revenue Generated: ₹" + revenue);
            System.out.println("Low Stock Products: " + stats.lowStockProducts());

        } catch (Exception exception) {
            System.out.println("Statistics unavailable: " + exception.getMessage());
        }

        long uptime = ManagementFactory.getRuntimeMXBean().getUptime();

        System.out.println("\nRUNTIME:");
        System.out.println("JVM Uptime: " + uptime / 1000 + " seconds");

        System.out.println("\nAPI DOCUMENTATION:");
        System.out.println("Swagger UI: http://localhost:8080/swagger-ui/index.html");
        System.out.println("OpenAPI: http://localhost:8080/v3/api-docs");
        System.out.println("Health: http://localhost:8080/actuator/health");

        System.out.println("\n======================================================");
        System.out.println("       APPLICATION STARTUP REPORT COMPLETED");
        System.out.println("======================================================");
        System.out.println();
    }

    private void printDatabaseDetails() {
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metadata = connection.getMetaData();

            System.out.println("Database: " + metadata.getDatabaseProductName());
            System.out.println("Database Version: " + metadata.getDatabaseProductVersion());

        } catch (SQLException exception) {
            System.out.println("Database details unavailable: " + exception.getMessage());
        }
    }
}
