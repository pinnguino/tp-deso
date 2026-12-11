package com.utn.deso.tp.api;

import com.utn.deso.tp.dto.CandidatoAEvaluarDTO;
import com.utn.deso.tp.dto.CandidatoClaveDTO;
import com.utn.deso.tp.dto.OrdenMeritoDTO;
import com.utn.deso.tp.entidad.evaluarcandidatos.Evaluacion;
import com.utn.deso.tp.servicios.GestorEvaluacion;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Endpoints de CU025 (evaluar candidatos) y CU028 (emitir orden de mérito).
 */
@RestController
@RequestMapping("/api/evaluaciones")
public class ControladorEvaluacion {

    private final GestorEvaluacion gestorEvaluacion;

    public ControladorEvaluacion(GestorEvaluacion gestorEvaluacion) {
        this.gestorEvaluacion = gestorEvaluacion;
    }

    /** CU025, paso 1: marca qué candidatos están habilitados para ser evaluados. */
    @PostMapping("/validar-cuestionarios")
    public List<CandidatoAEvaluarDTO> validarCuestionarios(@RequestBody List<CandidatoAEvaluarDTO> candidatos) {
        return gestorEvaluacion.validarCuestionariosActivos(candidatos);
    }

    /** CU025, pasos 5 a 7: genera una clave de ingreso por candidato. */
    @PostMapping("/claves")
    public List<CandidatoClaveDTO> generarClaves(@RequestBody List<CandidatoAEvaluarDTO> candidatos) {
        return gestorEvaluacion.generarClaves(candidatos);
    }

    /** CU025, pasos 8 a 14: crea la evaluación con los cuestionarios de los candidatos. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EvaluacionResponse generarEvaluacion(@RequestBody EvaluacionRequest request) {
        Evaluacion evaluacion = gestorEvaluacion.generarEvaluacion(request.idPuesto(), request.claves());
        return new EvaluacionResponse(evaluacion.getId());
    }

    /** CU028, pasos 2 y 3. */
    @PostMapping("/orden-merito")
    public OrdenMeritoDTO emitirOrdenDeMerito(@RequestBody OrdenMeritoRequest request) {
        return gestorEvaluacion.emitirOrdenDeMerito(request.idPuesto(), request.idsEvaluaciones());
    }

    public record EvaluacionRequest(Long idPuesto, List<CandidatoClaveDTO> claves) {
    }

    /** Sólo se expone el identificador: la entidad tiene relaciones JPA que no se serializan. */
    public record EvaluacionResponse(Long idEvaluacion) {
    }

    public record OrdenMeritoRequest(Long idPuesto, List<Long> idsEvaluaciones) {
    }
}
