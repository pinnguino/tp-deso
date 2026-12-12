package com.utn.deso.tp.entidad.evaluarcandidatos;

import com.utn.deso.tp.entidad.preguntas.ItemsRespuesta;
import com.utn.deso.tp.entidad.preguntas.Pregunta;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "respuesta_cuestionario")
@Getter
@Setter
@NoArgsConstructor
public class RespuestaCuestionario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer numeroBloque;

    private LocalDateTime fechaRespuesta;

    @ManyToOne(optional = false)
    @JoinColumn(name = "cuestionario_id")
    private Cuestionario cuestionario;

    @ManyToOne(optional = false)
    @JoinColumn(name = "pregunta_id")
    private Pregunta pregunta;

    @ManyToOne
    @JoinColumn(name = "item_respuesta_id")
    private ItemsRespuesta itemsRespuesta;
}
