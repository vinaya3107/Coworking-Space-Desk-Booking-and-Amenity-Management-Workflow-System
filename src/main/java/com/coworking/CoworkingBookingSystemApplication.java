package com.coworking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CoworkingBookingSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(CoworkingBookingSystemApplication.class, args);
        System.out.println("\n========================================================");
        System.out.println(" Co-working Desk Booking System is UP!");
        System.out.println(" H2 Console  : http://localhost:8080/h2-console");
        System.out.println(" API Base URL : http://localhost:8080/api");
        System.out.println("========================================================\n");
    }
}
