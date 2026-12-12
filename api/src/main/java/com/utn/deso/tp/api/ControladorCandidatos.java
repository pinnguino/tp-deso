package com.utn.deso.tp.api;

import com.utn.deso.tp.dto.CandidatoDTO;
import com.utn.deso.tp.dto.ResultadoImportacionDTO;
import com.utn.deso.tp.excepciones.ReglaNegocioException;
import com.utn.deso.tp.servicios.GestorCandidatos;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * Endpoints de CU006 (importar candidatos y consultarlos).
 */
@RestController
@RequestMapping("/api/candidatos")
public class ControladorCandidatos {

    private final GestorCandidatos gestorCandidatos;

    public ControladorCandidatos(GestorCandidatos gestorCandidatos) {
        this.gestorCandidatos = gestorCandidatos;
    }

    /** CU006, paso 4: importa desde una ruta del servidor. */
    @PostMapping("/importar")
    public ResultadoImportacionDTO importar(@RequestBody ImportarRequest request) {
        return gestorCandidatos.importarCandidatos(request.rutaArchivo());
    }

    /** CU006, paso 4: importa el archivo CSV subido desde el navegador. */
    @PostMapping(value = "/importar-archivo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResultadoImportacionDTO importarArchivo(@RequestPart("archivo") MultipartFile archivo) {
        try {
            return gestorCandidatos.importarCandidatos(archivo.getInputStream());
        } catch (IOException e) {
            throw new ReglaNegocioException("No se pudo leer el archivo " + archivo.getOriginalFilename());
        }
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
