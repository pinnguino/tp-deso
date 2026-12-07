package com.utn.deso.tp.entidad.competencias;
import com.utn.deso.tp.entidad.preguntas.Pregunta;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class Factor {
    private Long id;
    private String codigo;
    private String nombre;
    private String descripcion;
    private Integer nroOrden;
    private Boolean eliminado;
    private List<Pregunta> preguntas= new ArrayList<>();
}
