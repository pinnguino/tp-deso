package com.utn.deso.tp.api;

import com.utn.deso.tp.dto.OpcionDeRespuestaDTO;
import com.utn.deso.tp.dto.PreguntaDTO;
import com.utn.deso.tp.servicios.GestorPreguntas;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Endpoints de CU020 (gestión), CU021 (alta), CU022 (modificación), CU023 (baja) y CU029 (alta de opción de
 * respuesta). CU024 no expone búsqueda de opciones: el diagrama de clases no define ese método (decisión 11).
 */
@RestController
@RequestMapping("/api")
public class ControladorPreguntas {

    private final GestorPreguntas gestorPreguntas;

    public ControladorPreguntas(GestorPreguntas gestorPreguntas) {
        this.gestorPreguntas = gestorPreguntas;
    }

    /** CU020, pasos 3 y 4. */
    @GetMapping("/preguntas")
    public List<PreguntaDTO> buscar(@RequestParam(required = false) String competencia,
                                    @RequestParam(required = false) String factor,
                                    @RequestParam(required = false) String nombre) {
        return gestorPreguntas.buscarPreguntas(competencia, factor, nombre);
    }

    /** CU021, pasos 2 y 3. */
    @PostMapping("/preguntas")
    @ResponseStatus(HttpStatus.CREATED)
    public void darAlta(@RequestBody PreguntaDTO dto) {
        gestorPreguntas.darAltaPregunta(dto);
    }

    /** CU022, pasos 2 y 3. */
    @PutMapping("/preguntas")
    public void modificar(@RequestBody PreguntaDTO dto) {
        gestorPreguntas.modificarPregunta(dto);
    }

    /** CU023, paso 3. El usuario se recibe por parámetro para la auditoría (requerimiento especial). */
    @DeleteMapping("/preguntas/{id}")
    public void darBaja(@PathVariable Long id, @RequestParam String usuario) {
        gestorPreguntas.darBajaPregunta(id, usuario);
    }

    /** CU029, pasos 2 y 3. */
    @PostMapping("/opciones-respuesta")
    @ResponseStatus(HttpStatus.CREATED)
    public void darAltaOpcionRespuesta(@RequestBody OpcionDeRespuestaDTO dto) {
        gestorPreguntas.darAltaOpcionRespuesta(dto);
    }
}
