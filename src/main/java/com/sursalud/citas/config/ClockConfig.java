package com.sursalud.citas.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

/**
 * Reloj de la aplicacion en la zona horaria de la clinica.
 * Inyectarlo (en lugar de usar LocalDate.now()) permite pruebas deterministas.
 */
@Configuration
public class ClockConfig {

    @Bean
    public Clock clock(@Value("${sursalud.zona-horaria:America/Bogota}") String zonaHoraria) {
        return Clock.system(ZoneId.of(zonaHoraria));
    }
}
