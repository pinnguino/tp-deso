package com.utn.deso.tp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Estadísticas de la importación de candidatos (CU006, paso 4). Nuevo DTO: no figura en el diagrama
 * hasta que el equipo lo agregue.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ResultadoImportacionDTO {

    private Integer candidatosCreados;

    private Integer candidatosActualizados;

    private Integer candidatosEliminados;
}
