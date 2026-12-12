package com.utn.deso.tp.entidad.evaluarcandidatos;

import com.utn.deso.tp.entidad.puestos.Puesto;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "evaluacion")
@Getter
@Setter
@NoArgsConstructor
public class Evaluacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime fechaCreacion;

    private String nombreArchivoExcel;

    // Un puesto puede tener varias evaluaciones a lo largo del tiempo (CU028, paso 6)
    @ManyToOne(optional = false)
    @JoinColumn(name = "puesto_id")
    private Puesto puesto;

    @OneToMany(mappedBy = "evaluacion", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Cuestionario> cuestionarios = new ArrayList<>();

    public void agregarCuestionario(Cuestionario cuestionario) {
        this.cuestionarios.add(cuestionario);
        cuestionario.setEvaluacion(this);
    }
}
