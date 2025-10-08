package com.devcircle;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Main application class for DevCircle collaborative coding platform.
 * 
 * This class serves as the entry point for the Spring Boot application and enables
 * various Spring features including async processing, scheduled tasks, and transaction management.
 * 
 * Features enabled:
 * - Async processing for non-blocking operations
 * - Scheduled tasks for maintenance and cleanup
 * - Transaction management for data consistency
 * 
 * @author DevCircle Team
 * @version 1.0.0
 * @since 2025-10-08
 */
@SpringBootApplication
@EnableAsync
@EnableScheduling
@EnableTransactionManagement
public class DevCircleApplication {

    /**
     * Main method to start the Spring Boot application.
     * 
     * @param args Command line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(DevCircleApplication.class, args);
    }
}