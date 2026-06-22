package com.icbt.msc.PersonalFinancePro.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;


@OpenAPIDefinition(
      info = @Info(
              contact = @Contact(
                      name="ICBT",
                      email="ICBT@localhost",
                      url="localhost:8080"
              ),
              description = "Spring Boot Basic Startup",
              title = "Spring Boot Basic Startup",
              version = "1.0.0",
              license = @License(
                      name = "License",
                      url = "https://www.apache.org/licenses/LICENSE-2.0"

      ),
              termsOfService = "Terms of service"
      ),
        servers = {
                @Server( description = "Local Server", url = "http://localhost:8080" )
      },
        security = {
                @SecurityRequirement(name = "bearerAuth")
        }
)
@SecurityScheme(
        name = "bearerAuth",
        description = "JWT auth description",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        in = SecuritySchemeIn.HEADER
)
public class OpenApiConfig {
}
