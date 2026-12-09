package com.utn.deso.tp.servicios;

import com.utn.deso.tp.config.ConfiguracionCuestionario;
import com.utn.deso.tp.dao.CuestionarioDAO;
import com.utn.deso.tp.dto.CuestionarioDTO;
import com.utn.deso.tp.entidad.competencias.Competencia;
import com.utn.deso.tp.entidad.competencias.Factor;
import com.utn.deso.tp.entidad.evaluarcandidatos.Cuestionario;
import com.utn.deso.tp.entidad.evaluarcandidatos.Evaluacion;
import com.utn.deso.tp.entidad.evaluarcandidatos.RespuestaCuestionario;
import com.utn.deso.tp.entidad.evaluarcandidatos.TipoEstado;
import com.utn.deso.tp.entidad.preguntas.ItemsRespuesta;
import com.utn.deso.tp.entidad.preguntas.Pregunta;
import com.utn.deso.tp.entidad.puestos.Empresa;
import com.utn.deso.tp.entidad.puestos.Puesto;
import com.utn.deso.tp.entidad.puestos.PuestoCompetencia;
import com.utn.deso.tp.excepciones.ReglaNegocioException;
import com.utn.deso.tp.excepciones.ValidacionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GestorCuestionariosTest {

    @Mock
    private CuestionarioDAO cuestionarioDAO;

    private ConfiguracionCuestionario configuracion;

    private GestorCuestionarios gestor;

    @BeforeEach
    void setUp() {
        configuracion = new ConfiguracionCuestionario();
        configuracion.setCantidadMaximaAccesos(3);
        configuracion.setTiempoMaximoCompletarMinutos(60);
        configuracion.setTiempoMaximoActivoMinutos(120);
        configuracion.setPreguntasPorBloque(2);
        gestor = new GestorCuestionarios(cuestionarioDAO, configuracion);
    }

    @Test
    void obtenerCuestionarioActivoFallaSiNoExiste() {
        when(cuestionarioDAO.buscarActivoPorCandidato("C001")).thenReturn(Optional.empty());

        ReglaNegocioException excepcion = assertThrows(ReglaNegocioException.class,
                () -> gestor.obtenerCuestionarioActivo("C001"));

        assertTrue(excepcion.getMessage().contains("no posee un cuestionario activo"));
    }

    @Test
    void obtenerCuestionarioActivoDevuelvePantallaDeInstrucciones() {
        Cuestionario cuestionario = cuestionario(puestoConFactor(1, 2), TipoEstado.ACTIVO);
        when(cuestionarioDAO.buscarActivoPorCandidato("C001")).thenReturn(Optional.of(cuestionario));

        CuestionarioDTO dto = gestor.obtenerCuestionarioActivo("C001");

        assertEquals("ACTIVO", dto.getEstado());
        assertEquals(0, dto.getBloqueActual());
        assertEquals(0, dto.getTotalBloques());
        assertTrue(dto.getPreguntas().isEmpty());
    }

    @Test
    void iniciarCuestionarioAsignaPreguntasYActiva() {
        Cuestionario cuestionario = cuestionario(puestoConFactor(1, 2), TipoEstado.ACTIVO);
        when(cuestionarioDAO.buscarPorId(1L)).thenReturn(Optional.of(cuestionario));

        CuestionarioDTO dto = gestor.iniciarCuestionario(1L);

        assertEquals(TipoEstado.EN_PROCESO, cuestionario.getEstado());
        assertEquals(1, cuestionario.getCantidadAccesos());
        assertNotNull(cuestionario.getFechaInicio());
        assertEquals(2, cuestionario.getNumPregFactor());
        assertEquals(2, cuestionario.getNumPregBloque());
        assertEquals(2, cuestionario.getRespuestas().size());
        assertEquals(1, dto.getBloqueActual());
        assertEquals(1, dto.getTotalBloques());
        assertEquals(2, dto.getPreguntas().size());
        verify(cuestionarioDAO).actualizar(cuestionario);
    }

    @Test
    void iniciarCuestionarioBloqueaPorCantidadDeAccesos() {
        Cuestionario cuestionario = cuestionario(puestoConFactor(1, 2), TipoEstado.ACTIVO);
        cuestionario.setCantidadAccesos(3);
        when(cuestionarioDAO.buscarPorId(1L)).thenReturn(Optional.of(cuestionario));

        ReglaNegocioException excepcion = assertThrows(ReglaNegocioException.class,
                () -> gestor.iniciarCuestionario(1L));

        assertEquals("Se ha superado la cantidad máxima de accesos permitidos", excepcion.getMessage());
        assertEquals(TipoEstado.INCOMPLETO, cuestionario.getEstado());
        assertNotNull(cuestionario.getFechaCambioEstado());
    }

    @Test
    void iniciarCuestionarioBloqueaPorTiempoParaCompletar() {
        Cuestionario cuestionario = cuestionario(puestoConFactor(1, 2), TipoEstado.EN_PROCESO);
        cuestionario.setFechaInicio(LocalDateTime.now().minusMinutes(120));
        when(cuestionarioDAO.buscarPorId(1L)).thenReturn(Optional.of(cuestionario));

        ReglaNegocioException excepcion = assertThrows(ReglaNegocioException.class,
                () -> gestor.iniciarCuestionario(1L));

        assertTrue(excepcion.getMessage().contains("tiempo máximo para completar"));
        assertEquals(TipoEstado.INCOMPLETO, cuestionario.getEstado());
    }

    @Test
    void iniciarCuestionarioBloqueaPorTiempoEnEstadoActivo() {
        Cuestionario cuestionario = cuestionario(puestoConFactor(1, 2), TipoEstado.ACTIVO);
        cuestionario.setFechaCreacion(LocalDateTime.now().minusMinutes(200));
        when(cuestionarioDAO.buscarPorId(1L)).thenReturn(Optional.of(cuestionario));

        ReglaNegocioException excepcion = assertThrows(ReglaNegocioException.class,
                () -> gestor.iniciarCuestionario(1L));

        assertTrue(excepcion.getMessage().contains("estado activo"));
        assertEquals(TipoEstado.SIN_CONTESTAR, cuestionario.getEstado());
    }

    @Test
    void iniciarCuestionarioRechazaCompetenciaSinFactoresEvaluables() {
        Puesto puesto = puestoConFactor(1, 1);
        Cuestionario cuestionario = cuestionario(puesto, TipoEstado.ACTIVO);
        when(cuestionarioDAO.buscarPorId(1L)).thenReturn(Optional.of(cuestionario));

        ReglaNegocioException excepcion = assertThrows(ReglaNegocioException.class,
                () -> gestor.iniciarCuestionario(1L));

        assertTrue(excepcion.getMessage().contains("COMPETENCIA 1"));
        assertEquals(TipoEstado.ACTIVO, cuestionario.getEstado());
    }

    @Test
    void guardarRespuestasBloqueInformaPreguntasSinResponder() {
        configuracion.setPreguntasPorBloque(1);
        Cuestionario cuestionario = cuestionario(puestoConFactor(1, 2), TipoEstado.ACTIVO);
        when(cuestionarioDAO.buscarPorId(1L)).thenReturn(Optional.of(cuestionario));
        gestor.iniciarCuestionario(1L);

        ValidacionException excepcion = assertThrows(ValidacionException.class,
                () -> gestor.guardarRespuestasBloque(1L, Map.of()));

        assertEquals(1, excepcion.getErrores().size());
        assertTrue(excepcion.getErrores().get(0).contains("Pregunta sin responder"));
    }

    @Test
    void guardarRespuestasBloqueAvanzaAlSiguienteBloque() {
        configuracion.setPreguntasPorBloque(1);
        Cuestionario cuestionario = cuestionario(puestoConFactor(1, 2), TipoEstado.ACTIVO);
        when(cuestionarioDAO.buscarPorId(1L)).thenReturn(Optional.of(cuestionario));
        gestor.iniciarCuestionario(1L);

        Map<Long, Long> respuestas = respuestasDelBloque(cuestionario, 1);
        CuestionarioDTO dto = gestor.guardarRespuestasBloque(1L, respuestas);

        assertEquals(2, dto.getBloqueActual());
        assertEquals(2, dto.getTotalBloques());
        assertEquals(1, dto.getPreguntas().size());
        assertEquals(TipoEstado.EN_PROCESO, cuestionario.getEstado());
    }

    @Test
    void guardarUltimoBloqueCalculaResultadosYCompleta() {
        configuracion.setPreguntasPorBloque(1);
        Cuestionario cuestionario = cuestionario(puestoConFactor(1, 2), TipoEstado.ACTIVO);
        when(cuestionarioDAO.buscarPorId(1L)).thenReturn(Optional.of(cuestionario));
        gestor.iniciarCuestionario(1L);

        gestor.guardarRespuestasBloque(1L, respuestasDelBloque(cuestionario, 1));
        CuestionarioDTO dto = gestor.guardarRespuestasBloque(1L, respuestasDelBloque(cuestionario, 2));

        assertEquals(TipoEstado.COMPLETO, cuestionario.getEstado());
        assertNotNull(cuestionario.getFechaFin());
        assertEquals(4.0, cuestionario.getPuntajeObtenido(), 0.001);
        assertEquals(1, cuestionario.getResultados().size());
        assertEquals("COMPETENCIA 1", cuestionario.getResultados().get(0).getCompetencia().getNombre());
        assertEquals(2, dto.getTotalBloques());
    }

    @Test
    void finalizarCuestionariosVencidosActualizaAmbosEstados() {
        Cuestionario enProceso = cuestionario(puestoConFactor(1, 2), TipoEstado.EN_PROCESO);
        Cuestionario activo = cuestionario(puestoConFactor(1, 2), TipoEstado.ACTIVO);
        when(cuestionarioDAO.buscarEnProcesoVencidos(any())).thenReturn(List.of(enProceso));
        when(cuestionarioDAO.buscarActivosVencidos(any())).thenReturn(List.of(activo));

        gestor.finalizarCuestionariosVencidos();

        assertEquals(TipoEstado.INCOMPLETO, enProceso.getEstado());
        assertEquals(TipoEstado.SIN_CONTESTAR, activo.getEstado());
        assertNotNull(enProceso.getFechaCambioEstado());
        verify(cuestionarioDAO, times(2)).saveAll(anyList());
    }

    @Test
    void guardarRespuestasRechazaCuestionarioNoIniciado() {
        Cuestionario cuestionario = cuestionario(puestoConFactor(1, 2), TipoEstado.ACTIVO);
        when(cuestionarioDAO.buscarPorId(1L)).thenReturn(Optional.of(cuestionario));

        ReglaNegocioException excepcion = assertThrows(ReglaNegocioException.class,
                () -> gestor.guardarRespuestasBloque(1L, Map.of()));

        assertTrue(excepcion.getMessage().contains("no se encuentra en proceso"));
        assertNull(cuestionario.getFechaInicio());
    }

    private Map<Long, Long> respuestasDelBloque(Cuestionario cuestionario, int bloque) {
        Map<Long, Long> respuestas = new HashMap<>();
        for (RespuestaCuestionario respuesta : cuestionario.getRespuestas()) {
            if (respuesta.getNumeroBloque() == bloque) {
                respuestas.put(respuesta.getPregunta().getId(),
                        respuesta.getPregunta().getItems().get(0).getId());
            }
        }
        return respuestas;
    }

    private Cuestionario cuestionario(Puesto puesto, TipoEstado estado) {
        Evaluacion evaluacion = new Evaluacion();
        evaluacion.setId(1L);
        evaluacion.setPuesto(puesto);

        Cuestionario cuestionario = new Cuestionario();
        cuestionario.setId(1L);
        cuestionario.setEstado(estado);
        cuestionario.setFechaCreacion(LocalDateTime.now().minusMinutes(1));
        cuestionario.setCantidadAccesos(0);
        evaluacion.agregarCuestionario(cuestionario);
        return cuestionario;
    }

    private Puesto puestoConFactor(int cantidadFactores, int preguntasPorFactor) {
        Empresa empresa = new Empresa();
        empresa.setRazonSocial("ACME");

        Puesto puesto = new Puesto();
        puesto.setId(10L);
        puesto.setNombrePuesto("ANALISTA");
        puesto.setEmpresa(empresa);

        Competencia competencia = new Competencia();
        competencia.setId(1L);
        competencia.setNombre("COMPETENCIA 1");
        competencia.setEliminado(false);

        for (int numeroFactor = 1; numeroFactor <= cantidadFactores; numeroFactor++) {
            Factor factor = new Factor();
            factor.setId((long) numeroFactor);
            factor.setNombre("FACTOR " + numeroFactor);
            factor.setEliminado(false);
            factor.setCompetencia(competencia);

            for (int numeroPregunta = 1; numeroPregunta <= preguntasPorFactor; numeroPregunta++) {
                Pregunta pregunta = new Pregunta();
                pregunta.setId((long) (numeroFactor * 100 + numeroPregunta));
                pregunta.setNombre("PREGUNTA " + numeroFactor + "-" + numeroPregunta);
                pregunta.setEnunciado("ENUNCIADO");
                pregunta.setEliminado(false);
                pregunta.setFactor(factor);

                ItemsRespuesta item = new ItemsRespuesta();
                item.setId((long) (numeroFactor * 1000 + numeroPregunta));
                item.setOrden(1);
                item.setDescripcion("OPCION");
                item.setPonderacion(4.0);
                item.setPregunta(pregunta);
                pregunta.getItems().add(item);

                factor.getPreguntas().add(pregunta);
            }
            competencia.getFactores().add(factor);
        }

        PuestoCompetencia puestoCompetencia = new PuestoCompetencia();
        puestoCompetencia.setPonderacionRequerida(5.0);
        puestoCompetencia.setCompetencia(competencia);
        puesto.agregarCompetencia(puestoCompetencia);
        return puesto;
    }
}
