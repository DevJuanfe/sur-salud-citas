package com.sursalud.citas.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Metadatos de la documentacion OpenAPI publicada en Swagger UI.
 * El servidor relativo "/" evita errores de contenido mixto (http/https) detras del proxy de Render.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI surSaludOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("API Sur Salud - Gestion de citas medicas")
                        .version("1.0.0")
                        .description("API REST de la clinica Sur Salud (Soacha, Cundinamarca) para registrar pacientes, "
                                + "administrar medicos y su disponibilidad, agendar, reprogramar y cancelar citas "
                                + "sin duplicidad y generar reportes administrativos.")
                        .contact(new Contact()
                                .name("Juan Felipe Ardila Salazar")
                                .url("https://www.linkedin.com/in/juanfeardila")))
                .servers(List.of(new Server().url("/").description("Servidor actual")));
    }
}
