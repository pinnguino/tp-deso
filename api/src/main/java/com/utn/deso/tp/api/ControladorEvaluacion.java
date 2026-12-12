package com.utn.deso.tp.api;

import com.utn.deso.tp.dto.CandidatoAEvaluarDTO;
import com.utn.deso.tp.dto.CandidatoClaveDTO;
import com.utn.deso.tp.dto.EvaluacionResumenDTO;
import com.utn.deso.tp.dto.OrdenMeritoDTO;
import com.utn.deso.tp.dto.ReporteComparativoDTO;
import com.utn.deso.tp.entidad.evaluarcandidatos.Evaluacion;
import com.utn.deso.tp.servicios.GestorEvaluacion;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Endpoints de CU025 (evaluar candidatos), CU027 (reporte comparativo) y CU028 (orden de mérito).
 */
@RestController
@RequestMapping("/api/evaluaciones")
public class ControladorEvaluacion {

    private final GestorEvaluacion gestorEvaluacion;

    public ControladorEvaluacion(GestorEvaluacion gestorEvaluacion) {
        this.gestorEvaluacion = gestorEvaluacion;
    }

    /** CU028, paso 4: evaluaciones del puesto para poder elegir cuáles incluir. */
    @GetMapping
    public List<EvaluacionResumenDTO> listar(@RequestParam Long idPuesto) {
        return gestorEvaluacion.listarEvaluaciones(idPuesto);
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

    /** CU025, pasos 15 a 17: devuelve el archivo .xls con la lista de candidatos y claves. */
    @PostMapping("/exportar-claves")
    public ResponseEntity<byte[]> exportarClaves(@RequestBody ExportarRequest request) {
        byte[] archivo = gestorEvaluacion.generarExcelClaves(request.idPuesto(), request.claves());
        String nombre = gestorEvaluacion.nombreArchivoExcel(request.idPuesto());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + nombre + "\"")
                .contentType(MediaType.parseMediaType("application/vnd.ms-excel"))
                .body(archivo);
    }

    /** CU027: reporte comparativo de un candidato para un puesto. */
    @GetMapping("/reporte-comparativo")
    public ReporteComparativoDTO emitirReporteComparativo(@RequestParam Long idPuesto,
                                                          @RequestParam String nroCandidato) {
        return gestorEvaluacion.emitirReporteComparativo(nroCandidato, idPuesto);
    }

    /** CU028, pasos 2 y 3. */
    @PostMapping("/orden-merito")
    public OrdenMeritoDTO emitirOrdenDeMerito(@RequestBody OrdenMeritoRequest request) {
        return gestorEvaluacion.emitirOrdenDeMerito(request.idPuesto(), request.idsEvaluaciones());
    }

    public record EvaluacionRequest(Long idPuesto, List<CandidatoClaveDTO> claves) {
    }

    public record ExportarRequest(Long idPuesto, List<CandidatoClaveDTO> claves) {
    }

    /** Sólo se expone el identificador: la entidad tiene relaciones JPA que no se serializan. */
    public record EvaluacionResponse(Long idEvaluacion) {
    }

    public record OrdenMeritoRequest(Long idPuesto, List<Long> idsEvaluaciones) {
    }
}
