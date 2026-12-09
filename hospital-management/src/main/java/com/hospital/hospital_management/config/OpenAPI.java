package com.hospital.hospital_management.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Hospital Management System API",
                version = "1.0.0",
                description = """
                        REST API for managing hospital operations,
                        including users, patients, doctors, departments,
                        appointments, medical records, prescriptions,
                        and nurse observations.
                        """,
                contact = @Contact(
                        name = "Hospital Management System",
                        email = "support@hospital.com"
                ),
                license = @License(
                        name = "MIT License"
                )
        ),
        security = {
                @SecurityRequirement(name = "bearerAuth")
        }
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "Enter your JWT token to access protected endpoints."
)
public class OpenAPI {
}
