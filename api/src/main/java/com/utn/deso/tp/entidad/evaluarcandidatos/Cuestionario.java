package com.utn.deso.tp.entidad.evaluarcandidatos;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import com.utn.deso.tp.entidad.usuariosycandidatos.Candidato;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cuestionario")
@Getter
@Setter
@NoArgsConstructor
public class Cuestionario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Clave de ingreso aleatoria de 8 caracteres, letras y dígitos (CU025)
    private String claveIngreso;

    private LocalDateTime fechaCreacion;

    private LocalDateTime fechaInicio;

    private LocalDateTime fechaFin;

    private LocalDateTime fechaUltimoIngreso;

    private Integer cantidadAccesos;

    private Double puntajeObtenido;

    @Enumerated(EnumType.STRING)
    private TipoEstado estado;

    private LocalDateTime fechaCambioEstado;

    private Integer numPregFactor;

    private Integer numPregBloque;

    @ManyToOne(optional = false)
    @JoinColumn(name = "evaluacion_id")
    private Evaluacion evaluacion;

    @ManyToOne(optional = false)
    @JoinColumn(name = "nro_candidato")
    private Candidato candidato;

    @OneToMany(mappedBy = "cuestionario", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RespuestaCuestionario> respuestas = new ArrayList<>();

    @OneToMany(mappedBy = "cuestionario", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ResultadoCompetencia> resultados = new ArrayList<>();

    public void agregarRespuesta(RespuestaCuestionario respuesta) {
        this.respuestas.add(respuesta);
        respuesta.setCuestionario(this);
    }

    public void agregarResultado(ResultadoCompetencia resultado) {
        this.resultados.add(resultado);
        resultado.setCuestionario(this);
    }
}
