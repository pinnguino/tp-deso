package com.utn.deso.tp.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Parámetros del cuestionario tomados del repositorio de configuraciones (CU026, observación final).
 * Los valores se externalizan en application.properties; los defaults solo evitan nulos.
 */
@Component
@ConfigurationProperties(prefix = "app.cuestionario")
@Getter
@Setter
public class ConfiguracionCuestionario {

    private Integer cantidadMaximaAccesos = 3;

    private Integer tiempoMaximoCompletarMinutos = 60;

    private Integer tiempoMaximoActivoMinutos = 120;

    private Integer preguntasPorBloque = 5;
}
