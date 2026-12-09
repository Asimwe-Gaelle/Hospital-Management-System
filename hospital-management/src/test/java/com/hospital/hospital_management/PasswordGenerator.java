package com.hospital.hospital_management;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordGenerator {

    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        String encryptedPassword = encoder.encode("Admin@123");

        System.out.println("Generated BCrypt Password:");
        System.out.println(encryptedPassword);
    }
}