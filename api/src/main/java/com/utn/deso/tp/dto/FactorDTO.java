package com.utn.deso.tp.dto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FactorDTO {
    private Long id;
    private String codigo;
    private String nombre;
    private String descripcion;
    private Integer nroOrden;
    private String nombreCompetencia;
}
