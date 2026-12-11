package com.utn.deso.tp.api;

import com.utn.deso.tp.dto.CandidatoDTO;
import com.utn.deso.tp.dto.ResultadoImportacionDTO;
import com.utn.deso.tp.servicios.GestorCandidatos;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Endpoints de CU006 (importar candidatos).
 */
@RestController
@RequestMapping("/api/candidatos")
public class ControladorCandidatos {

    private final GestorCandidatos gestorCandidatos;

    public ControladorCandidatos(GestorCandidatos gestorCandidatos) {
        this.gestorCandidatos = gestorCandidatos;
    }

    /** CU006, paso 4: informa cuántos candidatos se crearon, actualizaron y marcaron como eliminados. */
    @PostMapping("/importar")
    public ResultadoImportacionDTO importar(@RequestBody ImportarRequest request) {
        return gestorCandidatos.importarCandidatos(request.rutaArchivo());
    }

    @GetMapping
    public List<CandidatoDTO> buscar(@RequestParam(required = false) String apellido,
                                     @RequestParam(required = false) String nombre,
                                     @RequestParam(required = false) String nroCandidato) {
        return gestorCandidatos.buscarCandidatos(apellido, nombre, nroCandidato);
    }

    public record ImportarRequest(String rutaArchivo) {
    }
}
