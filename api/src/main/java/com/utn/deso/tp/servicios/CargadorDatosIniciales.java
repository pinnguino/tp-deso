package com.utn.deso.tp.servicios;

import com.utn.deso.tp.dao.CandidatosDAO;
import com.utn.deso.tp.dto.CandidatoClaveDTO;
import com.utn.deso.tp.dto.CompetenciaDTO;
import com.utn.deso.tp.dto.EmpresaDTO;
import com.utn.deso.tp.dto.FactorDTO;
import com.utn.deso.tp.dto.ItemRespuestaDTO;
import com.utn.deso.tp.dto.OpcionDeRespuestaDTO;
import com.utn.deso.tp.dto.PreguntaDTO;
import com.utn.deso.tp.dto.PuestoCompetenciaDTO;
import com.utn.deso.tp.dto.PuestoDTO;
import com.utn.deso.tp.entidad.usuariosycandidatos.Candidato;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Datos de ejemplo del perfil dev para poder probar todos los CU sin cargar todo a mano.
 */
@Slf4j
@Component
@Profile("dev")
@RequiredArgsConstructor
public class CargadorDatosIniciales implements ApplicationRunner {

    private static final String EMPRESA = "CAPITAL HUMANO";
    private static final String PUESTO = "ANALISTA DE RRHH";
    private static final String OPCION = "ESCALA DE FRECUENCIA";

    private final GestorEmpresas gestorEmpresas;
    private final GestorCompetencias gestorCompetencias;
    private final GestorFactores gestorFactores;
    private final GestorPreguntas gestorPreguntas;
    private final GestorDePuestos gestorDePuestos;
    private final GestorEvaluacion gestorEvaluacion;
    private final CandidatosDAO candidatosDAO;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        cargarEmpresas();
        cargarCompetencias();
        cargarFactores();
        cargarOpcionYPreguntas();
        cargarPuesto();
        cargarCandidatos();
        cargarEvaluacion();
        log.info("Datos iniciales de dev cargados. Candidatos de prueba: C-1/30111222/CAND0001, "
                + "C-2/30222333/CAND0002, C-3/30333444/CAND0003");
    }

    private void cargarEmpresas() {
        if (!gestorEmpresas.listar().isEmpty()) {
            return;
        }
        crearEmpresa(EMPRESA, "30-11111111-1");
        crearEmpresa("ACME", "30-22222222-2");
    }

    private void cargarCompetencias() {
        if (!gestorCompetencias.gestionarCompetencias(null).isEmpty()) {
            return;
        }
        crearCompetencia("C1", "TRABAJO EN EQUIPO", "TRABAJO CON OTROS");
        crearCompetencia("C2", "COMUNICACION", "COMUNICACION EFECTIVA");
    }

    private void cargarFactores() {
        if (!gestorFactores.buscarFactores(null, null).isEmpty()) {
            return;
        }
        crearFactor("F1", "TRABAJO EN EQUIPO 1", 1, "TRABAJO EN EQUIPO");
        crearFactor("F2", "TRABAJO EN EQUIPO 2", 2, "TRABAJO EN EQUIPO");
        crearFactor("F3", "COMUNICACION 1", 1, "COMUNICACION");
        crearFactor("F4", "COMUNICACION 2", 2, "COMUNICACION");
    }

    private void cargarOpcionYPreguntas() {
        if (gestorPreguntas.buscarOpcionesRespuesta(OPCION).isEmpty()) {
            OpcionDeRespuestaDTO opcion = new OpcionDeRespuestaDTO();
            opcion.setNombre(OPCION);
            opcion.setDescripcion("ESCALA DE FRECUENCIA");
            opcion.setItems(new ArrayList<>(List.of(
                    new ItemRespuestaDTO(null, 1, "NUNCA", null),
                    new ItemRespuestaDTO(null, 2, "A VECES", null),
                    new ItemRespuestaDTO(null, 3, "CASI SIEMPRE", null),
                    new ItemRespuestaDTO(null, 4, "SIEMPRE", null))));
            gestorPreguntas.darAltaOpcionRespuesta(opcion);
        }

        Long idOpcion = gestorPreguntas.buscarOpcionesRespuesta(OPCION).get(0).getId();
        for (String nombreFactor : List.of("TRABAJO EN EQUIPO 1", "TRABAJO EN EQUIPO 2",
                "COMUNICACION 1", "COMUNICACION 2")) {
            if (!gestorPreguntas.buscarPreguntas(null, nombreFactor, null).isEmpty()) {
                continue;
            }
            Long idFactor = gestorFactores.buscarFactores(null, nombreFactor).get(0).getId();
            crearPregunta("P1", "PREGUNTA 1 DE " + nombreFactor, idFactor, idOpcion);
            crearPregunta("P2", "PREGUNTA 2 DE " + nombreFactor, idFactor, idOpcion);
        }
    }

    private void cargarPuesto() {
        if (!gestorDePuestos.filtrarBusquedaPuestos(null, null, null).isEmpty()) {
            return;
        }
        List<CompetenciaDTO> competencias = gestorCompetencias.gestionarCompetencias(null);
        PuestoDTO puesto = new PuestoDTO();
        puesto.setCodigo("P001");
        puesto.setNombrePuesto(PUESTO);
        puesto.setDescripcion("PUESTO DE ANALISIS DE RRHH");
        puesto.setEmpresa(EMPRESA);
        puesto.setCompetencias(new ArrayList<>(List.of(
                new PuestoCompetenciaDTO(idCompetencia(competencias, "TRABAJO EN EQUIPO"),
                        "TRABAJO EN EQUIPO", 5.0),
                new PuestoCompetenciaDTO(idCompetencia(competencias, "COMUNICACION"),
                        "COMUNICACION", 5.0))));
        gestorDePuestos.darAltaPuesto(puesto);
    }

    private void cargarCandidatos() {
        if (!candidatosDAO.buscarCandidatos(null, null, null).isEmpty()) {
            return;
        }
        candidatosDAO.guardar(candidato("C-1", "PEREZ", "ANA", "30111222", "M"));
        candidatosDAO.guardar(candidato("C-2", "GOMEZ", "LUIS", "30222333", "H"));
        candidatosDAO.guardar(candidato("C-3", "DIAZ", "MARIA", "30333444", "M"));
    }

    private void cargarEvaluacion() {
        Long idPuesto = gestorDePuestos.filtrarBusquedaPuestos(null, PUESTO, null).get(0).getId();
        if (!gestorEvaluacion.listarEvaluaciones(idPuesto).isEmpty()) {
            return;
        }
        gestorEvaluacion.generarEvaluacion(idPuesto, List.of(
                new CandidatoClaveDTO("C-1", "PEREZ", "ANA", "DNI", "30111222", "CAND0001"),
                new CandidatoClaveDTO("C-2", "GOMEZ", "LUIS", "DNI", "30222333", "CAND0002"),
                new CandidatoClaveDTO("C-3", "DIAZ", "MARIA", "DNI", "30333444", "CAND0003")));
    }

    private void crearEmpresa(String razonSocial, String cuit) {
        EmpresaDTO empresa = new EmpresaDTO();
        empresa.setRazonSocial(razonSocial);
        empresa.setCuit(cuit);
        gestorEmpresas.darAlta(empresa);
    }

    private void crearCompetencia(String codigo, String nombre, String descripcion) {
        CompetenciaDTO competencia = new CompetenciaDTO();
        competencia.setCodigo(codigo);
        competencia.setNombre(nombre);
        competencia.setDescripcion(descripcion);
        competencia.setTipo("ACTITUDINAL");
        gestorCompetencias.darAltaCompetencia(competencia);
    }

    private void crearFactor(String codigo, String nombre, Integer nroOrden, String nombreCompetencia) {
        FactorDTO factor = new FactorDTO();
        factor.setCodigo(codigo);
        factor.setNombre(nombre);
        factor.setDescripcion("FACTOR " + nombre);
        factor.setNroOrden(nroOrden);
        factor.setNombreCompetencia(nombreCompetencia);
        gestorFactores.darAltaFactor(factor);
    }

    private void crearPregunta(String nombre, String enunciado, Long idFactor, Long idOpcion) {
        PreguntaDTO pregunta = new PreguntaDTO();
        pregunta.setNombre(nombre);
        pregunta.setEnunciado(enunciado);
        pregunta.setIdFactor(idFactor);
        pregunta.setIdOpcionRespuesta(idOpcion);
        pregunta.setRespuestas(new ArrayList<>(List.of(
                new ItemRespuestaDTO(null, 1, null, 1.0),
                new ItemRespuestaDTO(null, 2, null, 2.0),
                new ItemRespuestaDTO(null, 3, null, 3.0),
                new ItemRespuestaDTO(null, 4, null, 4.0))));
        gestorPreguntas.darAltaPregunta(pregunta);
    }

    private Candidato candidato(String nro, String apellido, String nombre, String documento, String genero) {
        Candidato candidato = new Candidato();
        candidato.setNroCandidato(nro);
        candidato.setApellido(apellido);
        candidato.setNombre(nombre);
        candidato.setTipoDocumento("DNI");
        candidato.setNroDocumento(documento);
        candidato.setFechaNacimiento(LocalDate.of(1990, 1, 1));
        candidato.setGenero(genero);
        candidato.setNacionalidad("ARGENTINA");
        candidato.setEmail(nombre.toLowerCase() + "@test.com");
        candidato.setEscolaridad("UNIVERSITARIO");
        candidato.setEliminado(false);
        return candidato;
    }

    private Long idCompetencia(List<CompetenciaDTO> competencias, String nombre) {
        return competencias.stream()
                .filter(competencia -> nombre.equalsIgnoreCase(competencia.getNombre()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Falta la competencia " + nombre))
                .getId();
    }
}
