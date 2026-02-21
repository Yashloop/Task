/**
 * =============================================================================
 * TASKMANAGERAPPLICATION.JAVA - Main Application Entry Point
 * =============================================================================
 * 
 * This is the main entry point for the Spring Boot application.
 * The @SpringBootApplication annotation combines:
 * - @Configuration: Tags the class as a source of bean definitions
 * - @EnableAutoConfiguration: Enables Spring Boot's auto-configuration
 * - @ComponentScan: Scans for components in the current package and sub-packages
 * 
 * When you run this class, Spring Boot will:
 * 1. Start the embedded Tomcat server
 * 2. Initialize the Spring context
 * 3. Set up all beans and configurations
 * 4. Connect to the MySQL database
 * 5. Start listening for HTTP requests on port 8080
 */
package com.taskmanager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main application class
 * Run this class to start the Spring Boot server
 */
@SpringBootApplication
public class TaskManagerApplication {

    /**
     * Main method - Entry point of the application
     * 
     * @param args Command line arguments
     */
    public static void main(String[] args) {
        // SpringApplication.run bootstraps the application
        // It creates the Spring application context and starts the server
        SpringApplication.run(TaskManagerApplication.class, args);
        
        // Log startup message
        System.out.println("========================================");
        System.out.println("Task Manager Backend Started Successfully!");
        System.out.println("Server running on: http://localhost:8080");
        System.out.println("API Base URL: http://localhost:8080/api");
        System.out.println("========================================");
    }
}
