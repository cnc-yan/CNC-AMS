package com.cnc.dms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * CNC Dormitory Management System Main Application
 */
@SpringBootApplication
@ComponentScan("com.cnc.dms")
public class CncDormitorySystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(CncDormitorySystemApplication.class, args);
    }

}
