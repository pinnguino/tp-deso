package com.utn.deso.tp.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Habilita las tareas programadas del sistema (CU032).
 */
@Configuration
@EnableScheduling
@Profile("!test")
public class ConfiguracionTareas {
}
