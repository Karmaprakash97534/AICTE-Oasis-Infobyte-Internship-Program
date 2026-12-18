
package com.reservation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import jakarta.annotation.PostConstruct;

@SpringBootApplication
public class ReservationApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(ReservationApiApplication.class, args);
    }

    @PostConstruct
    public void initializeDatabase() {
        DBConnection.initializeDatabase();
        System.out.println("SQLite Database Initialized Successfully!");
    }
}
