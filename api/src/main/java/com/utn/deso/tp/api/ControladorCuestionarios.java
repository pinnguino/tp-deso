package com.utn.deso.tp.api;

import com.utn.deso.tp.dto.CuestionarioDTO;
import com.utn.deso.tp.servicios.GestorCuestionarios;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Endpoints de CU026 (completar cuestionario). No pasan por el interceptor de sesión: el candidato no recibe
 * token, se identifica con la clave de ingreso (CU001, paso 3.A).
 */
@RestController
@RequestMapping("/api/cuestionarios")
public class ControladorCuestionarios {

    private final GestorCuestionarios gestorCuestionarios;

    public ControladorCuestionarios(GestorCuestionarios gestorCuestionarios) {
        this.gestorCuestionarios = gestorCuestionarios;
    }

    /** CU026, pasos 1 y 2: pantalla de instrucciones del cuestionario activo del candidato. */
    @GetMapping("/{nroCandidato}/activo")
    public CuestionarioDTO obtenerActivo(@PathVariable String nroCandidato) {
        return gestorCuestionarios.obtenerCuestionarioActivo(nroCandidato);
    }

    /** CU026, paso 3: inicia el cuestionario y devuelve el primer bloque. */
    @PostMapping("/{id}/iniciar")
    public CuestionarioDTO iniciar(@PathVariable Long id) {
        return gestorCuestionarios.iniciarCuestionario(id);
    }

    /** CU026, pasos 4 a 6: guarda las respuestas del bloque actual ({idPregunta: idOpcionDeRespuesta}). */
    @PutMapping("/{id}/respuestas")
    public CuestionarioDTO guardarRespuestas(@PathVariable Long id, @RequestBody Map<Long, Long> respuestas) {
        return gestorCuestionarios.guardarRespuestasBloque(id, respuestas);
    }
}
