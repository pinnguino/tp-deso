package com.utn.deso.tp.api;

import com.utn.deso.tp.dto.PuestoCompetenciaDTO;
import com.utn.deso.tp.dto.PuestoDTO;
import com.utn.deso.tp.servicios.GestorDePuestos;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Endpoints de CU008 (gestión), CU009 (alta), CU010 (modificación), CU011 (baja) y los datos de puesto
 * que necesita CU025.
 */
@RestController
@RequestMapping("/api/puestos")
public class ControladorPuestos {

    private final GestorDePuestos gestorDePuestos;

    public ControladorPuestos(GestorDePuestos gestorDePuestos) {
        this.gestorDePuestos = gestorDePuestos;
    }

    /** CU008: filtro por código, nombre o empresa (criterio "contiene"). */
    @GetMapping
    public List<PuestoDTO> buscar(@RequestParam(required = false) String codigo,
                                  @RequestParam(required = false) String nombre,
                                  @RequestParam(required = false) String empresa) {
        return gestorDePuestos.filtrarBusquedaPuestos(codigo, nombre, empresa);
    }

    /** Datos completos de un puesto, con sus competencias, para precargar la modificación (CU010). */
    @GetMapping("/{id}")
    public PuestoDTO obtener(@PathVariable Long id) {
        return gestorDePuestos.buscarPuestoPorId(id);
    }

    /** CU009, pasos 2 y 3. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void darAlta(@RequestBody PuestoDTO dto) {
        gestorDePuestos.darAltaPuesto(dto);
    }

    /** CU010, pasos 2 y 3. */
    @PutMapping
    public void modificar(@RequestBody PuestoDTO dto) {
        gestorDePuestos.modificarPuesto(dto);
    }

    /** CU011, pasos 2 y 3. El usuario se toma de la sesión para la auditoría (requerimiento especial). */
    @DeleteMapping("/{id}")
    public void darBaja(@PathVariable Long id, @RequestAttribute("usuario") String usuario) {
        gestorDePuestos.darBajaPuesto(id, usuario);
    }

    /** CU025, paso 2: competencias del puesto con su ponderación requerida. */
    @GetMapping("/{id}/competencias")
    public List<PuestoCompetenciaDTO> competencias(@PathVariable Long id) {
        return gestorDePuestos.getPuestoCompetencia(id);
    }

    /** CU025, paso 3: condiciones de los factores del puesto. */
    @GetMapping("/{id}/condiciones-factores")
    public List<String> condicionesFactores(@PathVariable Long id) {
        return gestorDePuestos.validarCompetenciasFactores(id);
    }
}
