package com.utn.deso.tp.entidad.competencias;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;
@Getter
@Setter
@NoArgsConstructor

public class Competencia {
    private Long id;
    private String codigo;
    private String nombre;
    private String descripcion;
    private TipoCompetencia tipo;
    private String caracteristicaEspecifica;
    private Boolean eliminado;
    private List<Factor> factores= new ArrayList<>();
}
