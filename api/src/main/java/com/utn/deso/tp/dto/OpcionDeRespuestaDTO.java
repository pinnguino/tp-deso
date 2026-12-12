package com.utn.deso.tp.dto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OpcionDeRespuestaDTO {
    private Long id;
    private String nombre;
    private String descripcion;
    private List <ItemRespuestaDTO> items;
}
