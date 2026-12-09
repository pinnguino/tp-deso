package com.utn.deso.tp.servicios;

import com.utn.deso.tp.config.ConfiguracionCuestionario;
import com.utn.deso.tp.dao.CandidatosDAO;
import com.utn.deso.tp.dao.CuestionarioDAO;
import com.utn.deso.tp.dao.EvaluacionDAO;
import com.utn.deso.tp.dao.PuestoDAO;
import com.utn.deso.tp.dto.CandidatoEvaluacionDTO;
import com.utn.deso.tp.dto.ClaveCandidatoDTO;
import com.utn.deso.tp.dto.OrdenMeritoDTO;
import com.utn.deso.tp.dto.ReporteComparativoDTO;
import com.utn.deso.tp.entidad.competencias.Competencia;
import com.utn.deso.tp.entidad.evaluarcandidatos.Cuestionario;
import com.utn.deso.tp.entidad.evaluarcandidatos.Evaluacion;
import com.utn.deso.tp.entidad.evaluarcandidatos.ResultadoCompetencia;
import com.utn.deso.tp.entidad.evaluarcandidatos.TipoEstado;
import com.utn.deso.tp.entidad.puestos.Empresa;
import com.utn.deso.tp.entidad.puestos.Puesto;
import com.utn.deso.tp.entidad.puestos.PuestoCompetencia;
import com.utn.deso.tp.entidad.usuariosycandidatos.Candidato;
import com.utn.deso.tp.excepciones.ReglaNegocioException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GestorEvaluacionTest {

    @Mock
    private EvaluacionDAO evaluacionDAO;

    @Mock
    private CuestionarioDAO cuestionarioDAO;

    @Mock
    private PuestoDAO puestoDAO;

    @Mock
    private CandidatosDAO candidatosDAO;

    @Mock
    private GestorPuestos gestorPuestos;

    private ConfiguracionCuestionario configuracion;

    private GestorEvaluacion gestor;

    @BeforeEach
    void setUp() {
        configuracion = new ConfiguracionCuestionario();
        configuracion.setPreguntasPorBloque(5);
        gestor = new GestorEvaluacion(evaluacionDAO, cuestionarioDAO, puestoDAO, candidatosDAO,
                gestorPuestos, configuracion);
    }

    @Test
    void validarCuestionariosActivosMarcaInhabilitados() {
        CandidatoEvaluacionDTO conActivo = candidatoDto("C001");
        CandidatoEvaluacionDTO libre = candidatoDto("C002");
        when(cuestionarioDAO.buscarCuestionariosActivos("C001")).thenReturn(List.of(new Cuestionario()));
        when(cuestionarioDAO.buscarCuestionariosActivos("C002")).thenReturn(List.of());

        List<CandidatoEvaluacionDTO> resultado = gestor.validarCuestionariosActivos(List.of(conActivo, libre));

        assertFalse(resultado.get(0).getHabilitado());
        assertTrue(resultado.get(1).getHabilitado());
    }

    @Test
    void seleccionarPuestoYValidarCondicionesDeleganEnGestorPuestos() {
        when(gestorPuestos.getPuestoCompetencia(10L)).thenReturn(List.of());
        when(gestorPuestos.validarCompetenciasFactores(10L)).thenReturn(List.of("COMPETENCIA 1"));

        assertTrue(gestor.seleccionarPuesto(10L).isEmpty());
        assertEquals(List.of("COMPETENCIA 1"), gestor.validarCondicionesFactores(10L));
    }

    @Test
    void generarClavesGeneraOchoCaracteresAlfanumericosDistintos() {
        when(cuestionarioDAO.existeClaveIngreso(anyString())).thenReturn(false);

        List<ClaveCandidatoDTO> claves = gestor.generarClaves(List.of(candidatoDto("C001"), candidatoDto("C002")));

        assertEquals(2, claves.size());
        for (ClaveCandidatoDTO clave : claves) {
            assertEquals(8, clave.getClaveIngreso().length());
            assertTrue(clave.getClaveIngreso().matches("[A-Z0-9]{8}"));
        }
        assertFalse(claves.get(0).getClaveIngreso().equals(claves.get(1).getClaveIngreso()));
    }

    @Test
    void generarEvaluacionCreaCuestionariosActivos() {
        Puesto puesto = puesto();
        Candidato candidato = candidato("C001");
        when(puestoDAO.buscarPorId(10L)).thenReturn(Optional.of(puesto));
        when(candidatosDAO.buscarPorId("C001")).thenReturn(Optional.of(candidato));
        when(evaluacionDAO.guardar(any(Evaluacion.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        Evaluacion evaluacion = gestor.generarEvaluacion(10L,
                List.of(new ClaveCandidatoDTO("C001", "PEREZ", "JUAN", "DNI", "30111222", "ABC12345")));

        assertEquals(puesto, evaluacion.getPuesto());
        assertEquals(1, evaluacion.getCuestionarios().size());
        Cuestionario cuestionario = evaluacion.getCuestionarios().get(0);
        assertEquals(TipoEstado.ACTIVO, cuestionario.getEstado());
        assertEquals("ABC12345", cuestionario.getClaveIngreso());
        assertEquals(candidato, cuestionario.getCandidato());
        assertEquals(0, cuestionario.getCantidadAccesos());
        assertTrue(evaluacion.getNombreArchivoExcel().matches("\\d{4}-\\d{2}-\\d{2}-\\d{2}-\\d{2}-ANALISTA\\.xls"));
    }

    @Test
    void emitirReporteComparativoArmaCompetenciasDelPuesto() {
        Puesto puesto = puesto();
        Cuestionario cuestionario = cuestionarioCompleto(puesto, candidato("C001"), 6.0, TipoEstado.COMPLETO);
        when(puestoDAO.buscarPorId(10L)).thenReturn(Optional.of(puesto));
        when(cuestionarioDAO.buscarCompletosPorPuesto(10L)).thenReturn(List.of(cuestionario));

        ReporteComparativoDTO reporte = gestor.emitirReporteComparativo("C001", 10L);

        assertEquals("ANALISTA", reporte.getNombrePuesto());
        assertEquals("PEREZ, JUAN", reporte.getNombreCandidato());
        assertEquals(1, reporte.getCompetencias().size());
        assertEquals(5.0, reporte.getCompetencias().get(0).getPonderacionRequerida());
        assertEquals(6.0, reporte.getCompetencias().get(0).getPuntajeObtenido());
    }

    @Test
    void emitirOrdenDeMeritoClasificaCandidatos() {
        Puesto puesto = puesto();
        Evaluacion evaluacion = new Evaluacion();
        evaluacion.setPuesto(puesto);
        evaluacion.agregarCuestionario(cuestionarioCompleto(puesto, candidato("C001"), 6.0, TipoEstado.COMPLETO));
        evaluacion.agregarCuestionario(cuestionarioCompleto(puesto, candidato("C002"), 4.0, TipoEstado.COMPLETO));
        evaluacion.agregarCuestionario(cuestionarioCompleto(puesto, candidato("C003"), 0.0, TipoEstado.EN_PROCESO));

        when(puestoDAO.buscarPorId(10L)).thenReturn(Optional.of(puesto));
        when(evaluacionDAO.buscarPorPuesto(10L)).thenReturn(List.of(evaluacion));

        OrdenMeritoDTO orden = gestor.emitirOrdenDeMerito(10L, List.of());

        assertEquals(1, orden.getCandidatosAprobados().size());
        assertEquals(6.0, orden.getCandidatosAprobados().get(0).getPuntajeObtenido());
        assertEquals(1, orden.getCandidatosNoAprobados().size());
        assertEquals(1, orden.getOtrosCandidatos().size());
        assertEquals(TipoEstado.EN_PROCESO.name(), orden.getOtrosCandidatos().get(0).getEstadoCuestionario());
    }

    @Test
    void emitirOrdenDeMeritoOrdenaAprobadosPorPuntaje() {
        Puesto puesto = puesto();
        Evaluacion evaluacion = new Evaluacion();
        evaluacion.setPuesto(puesto);
        evaluacion.agregarCuestionario(cuestionarioCompleto(puesto, candidato("C001"), 6.0, TipoEstado.COMPLETO));
        evaluacion.agregarCuestionario(cuestionarioCompleto(puesto, candidato("C002"), 9.0, TipoEstado.COMPLETO));

        when(puestoDAO.buscarPorId(10L)).thenReturn(Optional.of(puesto));
        when(evaluacionDAO.buscarPorPuesto(10L)).thenReturn(List.of(evaluacion));

        OrdenMeritoDTO orden = gestor.emitirOrdenDeMerito(10L, List.of());

        assertEquals(9.0, orden.getCandidatosAprobados().get(0).getPuntajeObtenido());
        assertEquals(6.0, orden.getCandidatosAprobados().get(1).getPuntajeObtenido());
    }

    @Test
    void emitirOrdenDeMeritoFallaSiNoHayEvaluaciones() {
        when(puestoDAO.buscarPorId(10L)).thenReturn(Optional.of(puesto()));
        when(evaluacionDAO.buscarPorPuesto(10L)).thenReturn(List.of());

        ReglaNegocioException excepcion = assertThrows(ReglaNegocioException.class,
                () -> gestor.emitirOrdenDeMerito(10L, null));

        assertEquals("El puesto no posee evaluaciones", excepcion.getMessage());
    }

    @Test
    void exportarAExcelEscribeElArchivo() {
        Evaluacion evaluacion = new Evaluacion();
        evaluacion.setNombreArchivoExcel("2026-01-01-10-00-ANALISTA.xls");
        when(evaluacionDAO.buscarPorPuesto(10L)).thenReturn(List.of(evaluacion));

        boolean resultado = gestor.exportarAExcel(tempDir.toString(), 10L,
                List.of(new ClaveCandidatoDTO("C001", "PEREZ", "JUAN", "DNI", "30111222", "ABC12345")));

        assertTrue(resultado);
        assertTrue(Files.exists(tempDir.resolve("2026-01-01-10-00-ANALISTA.xls")));
    }

    @Test
    void exportarResultadosCsvEscribeEncabezadoYFilas(@TempDir Path directorio) throws IOException {
        Puesto puesto = puesto();
        Cuestionario cuestionario = cuestionarioCompleto(puesto, candidato("C001"), 6.0, TipoEstado.COMPLETO);
        when(puestoDAO.buscarPorId(10L)).thenReturn(Optional.of(puesto));
        when(cuestionarioDAO.buscarCompletosPorPuesto(10L)).thenReturn(List.of(cuestionario));

        boolean resultado = gestor.exportarResultadosCSV(directorio.toString(), 10L, null, null);

        assertTrue(resultado);
        try (var archivos = Files.list(directorio)) {
            Path archivo = archivos.findFirst().orElseThrow();
            String contenido = Files.readString(archivo, StandardCharsets.UTF_8);
            assertTrue(contenido.startsWith("Nro candidato;Apellido;Nombre;Tipo documento;Nro documento;"
                    + "Código Competencia;Resultado;Nombre puesto;Código puesto;Fecha finalización cuestionario"));
            assertTrue(contenido.contains("C001;PEREZ;JUAN;DNI;30111222;C1;6.0;ANALISTA;P001;"));
        }
    }

    private CandidatoEvaluacionDTO candidatoDto(String nroCandidato) {
        return new CandidatoEvaluacionDTO(nroCandidato, "PEREZ", "JUAN", "DNI", "30111222", true);
    }

    private Candidato candidato(String nroCandidato) {
        return new Candidato(nroCandidato, "PEREZ", "JUAN", "DNI", "30111222",
                LocalDate.of(1985, 5, 12), "M", "ARGENTINA", "juan.perez@example.com",
                "UNIVERSITARIO", false);
    }

    private Puesto puesto() {
        Empresa empresa = new Empresa();
        empresa.setRazonSocial("ACME");

        Puesto puesto = new Puesto();
        puesto.setId(10L);
        puesto.setCodigo("P001");
        puesto.setNombrePuesto("ANALISTA");
        puesto.setEmpresa(empresa);

        Competencia competencia = new Competencia();
        competencia.setId(1L);
        competencia.setCodigo("C1");
        competencia.setNombre("COMPETENCIA 1");
        competencia.setEliminado(false);

        PuestoCompetencia puestoCompetencia = new PuestoCompetencia();
        puestoCompetencia.setPonderacionRequerida(5.0);
        puestoCompetencia.setCompetencia(competencia);
        puesto.agregarCompetencia(puestoCompetencia);
        return puesto;
    }

    private Cuestionario cuestionarioCompleto(Puesto puesto, Candidato candidato, double puntaje, TipoEstado estado) {
        Evaluacion evaluacion = new Evaluacion();
        evaluacion.setPuesto(puesto);

        Cuestionario cuestionario = new Cuestionario();
        cuestionario.setEstado(estado);
        cuestionario.setCandidato(candidato);
        cuestionario.setPuntajeObtenido(puntaje);
        cuestionario.setFechaInicio(LocalDateTime.now().minusMinutes(30));
        cuestionario.setFechaFin(LocalDateTime.now());
        cuestionario.setCantidadAccesos(1);
        evaluacion.agregarCuestionario(cuestionario);

        ResultadoCompetencia resultado = new ResultadoCompetencia();
        resultado.setCompetencia(puesto.getCompetencias().get(0).getCompetencia());
        resultado.setPuntajeObtenido(puntaje);
        resultado.setFechaCalculo(LocalDateTime.now());
        cuestionario.agregarResultado(resultado);
        return cuestionario;
    }

    @TempDir
    Path tempDir;
}
