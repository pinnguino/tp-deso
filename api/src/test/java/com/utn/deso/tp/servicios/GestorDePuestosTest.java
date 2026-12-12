package com.utn.deso.tp.servicios;

import com.utn.deso.tp.dao.CompetenciaDAO;
import com.utn.deso.tp.dao.PuestoDAO;
import com.utn.deso.tp.dto.PuestoCompetenciaDTO;
import com.utn.deso.tp.dto.PuestoDTO;
import com.utn.deso.tp.entidad.competencias.Competencia;
import com.utn.deso.tp.entidad.competencias.Factor;
import com.utn.deso.tp.entidad.preguntas.Pregunta;
import com.utn.deso.tp.entidad.puestos.Empresa;
import com.utn.deso.tp.entidad.puestos.Puesto;
import com.utn.deso.tp.entidad.puestos.PuestoCompetencia;
import com.utn.deso.tp.excepciones.ReglaNegocioException;
import com.utn.deso.tp.excepciones.ValidacionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GestorDePuestosTest {

    @Mock
    private PuestoDAO puestoDAO;

    @Mock
    private CompetenciaDAO competenciaDAO;

    @Mock
    private GestorAuditoria gestorAuditoria;

    private GestorDePuestos gestor;

    @BeforeEach
    void setUp() {
        gestor = new GestorDePuestos(puestoDAO, competenciaDAO, gestorAuditoria);
    }

    @Test
    void darAltaPuestoGuardaEnMayusculasYConCompetencias() {
        PuestoDTO dto = dtoValido();
        when(puestoDAO.existePorCodigo("P001")).thenReturn(false);
        when(puestoDAO.buscarPorNombre("ANALISTA")).thenReturn(Optional.empty());
        when(puestoDAO.buscarEmpresaPorRazonSocial("ACME")).thenReturn(Optional.of(empresa()));
        when(competenciaDAO.buscarPorId(1L)).thenReturn(competencia(1L));

        gestor.darAltaPuesto(dto);

        ArgumentCaptor<Puesto> captor = ArgumentCaptor.forClass(Puesto.class);
        verify(puestoDAO).guardar(captor.capture());
        Puesto puesto = captor.getValue();
        assertEquals("P001", puesto.getCodigo());
        assertEquals("ANALISTA", puesto.getNombrePuesto());
        assertEquals("ACME", puesto.getEmpresa().getRazonSocial());
        assertEquals(1, puesto.getCompetencias().size());
        assertEquals(5.0, puesto.getCompetencias().get(0).getPonderacionRequerida());
        assertEquals(puesto, puesto.getCompetencias().get(0).getPuesto());
    }

    @Test
    void darAltaPuestoInformaTodasLasOmisiones() {
        PuestoDTO dto = new PuestoDTO();

        ValidacionException excepcion = assertThrows(ValidacionException.class, () -> gestor.darAltaPuesto(dto));

        assertTrue(excepcion.getErrores().size() >= 5);
        verify(puestoDAO, never()).guardar(any());
    }

    @Test
    void darAltaPuestoRechazaCodigoONombreExistente() {
        when(puestoDAO.existePorCodigo("P001")).thenReturn(true);

        ReglaNegocioException excepcion = assertThrows(ReglaNegocioException.class,
                () -> gestor.darAltaPuesto(dtoValido()));

        assertEquals("El código y/o nombre del puesto ya existen", excepcion.getMessage());
        verify(puestoDAO, never()).guardar(any());
    }

    @Test
    void darAltaPuestoRechazaEmpresaInexistente() {
        when(puestoDAO.existePorCodigo("P001")).thenReturn(false);
        when(puestoDAO.buscarPorNombre("ANALISTA")).thenReturn(Optional.empty());
        when(puestoDAO.buscarEmpresaPorRazonSocial("ACME")).thenReturn(Optional.empty());

        ReglaNegocioException excepcion = assertThrows(ReglaNegocioException.class,
                () -> gestor.darAltaPuesto(dtoValido()));

        assertEquals("La empresa indicada no existe", excepcion.getMessage());
    }

    @Test
    void darAltaPuestoRechazaPonderacionFueraDeRango() {
        PuestoDTO dto = dtoValido();
        dto.getCompetencias().get(0).setPonderacionRequerida(15.0);

        ValidacionException excepcion = assertThrows(ValidacionException.class, () -> gestor.darAltaPuesto(dto));

        assertTrue(excepcion.getErrores().stream().anyMatch(error -> error.contains("entre 0 y 10")));
    }

    @Test
    void modificarPuestoActualizaDatosYCompetencias() {
        Puesto puesto = puestoConCompetencia();
        PuestoDTO dto = dtoValido();
        dto.setId(10L);
        dto.setNombrePuesto("ANALISTA SR");

        when(puestoDAO.buscarPorId(10L)).thenReturn(puesto);
        when(puestoDAO.buscarPorNombre("ANALISTA SR")).thenReturn(Optional.empty());
        when(puestoDAO.buscarEmpresaPorRazonSocial("ACME")).thenReturn(Optional.of(empresa()));
        when(competenciaDAO.buscarPorId(1L)).thenReturn(competencia(1L));

        gestor.modificarPuesto(dto);

        assertEquals("ANALISTA SR", puesto.getNombrePuesto());
        assertEquals(1, puesto.getCompetencias().size());
        verify(puestoDAO).actualizar(puesto);
    }

    @Test
    void modificarPuestoNoCambiaCompetenciasSiHayCuestionarios() {
        Puesto puesto = puestoConCompetencia();
        PuestoDTO dto = dtoValido();
        dto.setId(10L);
        dto.getCompetencias().get(0).setIdCompetencia(2L);

        when(puestoDAO.buscarPorId(10L)).thenReturn(puesto);
        when(puestoDAO.buscarPorNombre("ANALISTA")).thenReturn(Optional.empty());
        when(puestoDAO.existeCuestionarioParaPuesto(10L)).thenReturn(true);

        ReglaNegocioException excepcion = assertThrows(ReglaNegocioException.class,
                () -> gestor.modificarPuesto(dto));

        assertTrue(excepcion.getMessage().contains("cuestionarios generados"));
        verify(puestoDAO, never()).actualizar(any());
    }

    @Test
    void darBajaPuestoRechazaPuestoEnUso() {
        when(puestoDAO.buscarPorId(10L)).thenReturn(puestoConCompetencia());
        when(puestoDAO.existeEvaluacionParaPuesto(10L)).thenReturn(true);

        ReglaNegocioException excepcion = assertThrows(ReglaNegocioException.class,
                () -> gestor.darBajaPuesto(10L, "DOCENTE"));

        assertEquals("El puesto ANALISTA está siendo usado en la base de datos y no puede eliminarse",
                excepcion.getMessage());
        verify(puestoDAO, never()).eliminar(10L);
        Mockito.verifyNoInteractions(gestorAuditoria);
    }

    @Test
    void darBajaPuestoEliminaLogicamenteYAudita() {
        when(puestoDAO.buscarPorId(10L)).thenReturn(puestoConCompetencia());
        when(puestoDAO.existeEvaluacionParaPuesto(10L)).thenReturn(false);

        gestor.darBajaPuesto(10L, "DOCENTE");

        verify(puestoDAO).eliminar(10L);
        verify(gestorAuditoria).registrarOperacion("DOCENTE", "Baja de puesto: ANALISTA", "Puesto");
    }

    @Test
    void darBajaPuestoInexistenteLanzaExcepcion() {
        when(puestoDAO.buscarPorId(99L)).thenReturn(null);

        ReglaNegocioException excepcion = assertThrows(ReglaNegocioException.class,
                () -> gestor.darBajaPuesto(99L, "DOCENTE"));

        assertEquals("El puesto no existe", excepcion.getMessage());
    }

    @Test
    void filtrarBusquedaNormalizaParametrosYMapea() {
        when(puestoDAO.buscarPorCriterio("", "ANALISTA", "ACME")).thenReturn(List.of(puestoConCompetencia()));

        List<PuestoDTO> resultado = gestor.filtrarBusquedaPuestos(null, " analista ", "acme");

        assertEquals(1, resultado.size());
        assertEquals("ANALISTA", resultado.get(0).getNombrePuesto());
        assertEquals("ACME", resultado.get(0).getEmpresa());
        assertTrue(resultado.get(0).getCompetencias().isEmpty());
    }

    @Test
    void getPuestoCompetenciaDevuelvePonderaciones() {
        when(puestoDAO.buscarPorId(10L)).thenReturn(puestoConCompetencia());

        List<PuestoCompetenciaDTO> resultado = gestor.getPuestoCompetencia(10L);

        assertEquals(1, resultado.size());
        assertEquals("COMPETENCIA 1", resultado.get(0).getNombreCompetencia());
        assertEquals(5.0, resultado.get(0).getPonderacionRequerida());
    }

    @Test
    void buscarPuestoPorIdDevuelveLosDatosCompletosConCompetencias() {
        when(puestoDAO.buscarPorId(10L)).thenReturn(puestoConCompetencia());

        PuestoDTO dto = gestor.buscarPuestoPorId(10L);

        assertEquals(10L, dto.getId());
        assertEquals("P001", dto.getCodigo());
        assertEquals("ANALISTA", dto.getNombrePuesto());
        assertEquals("ACME", dto.getEmpresa());
        assertEquals(1, dto.getCompetencias().size());
        assertEquals("COMPETENCIA 1", dto.getCompetencias().get(0).getNombreCompetencia());
    }

    @Test
    void validarCompetenciasFactoresDetectaCompetenciaSinFactores() {
        when(puestoDAO.buscarPorId(10L)).thenReturn(puestoConCompetencia());

        List<String> noEvaluables = gestor.validarCompetenciasFactores(10L);

        assertEquals(List.of("COMPETENCIA 1"), noEvaluables);
    }

    @Test
    void validarCompetenciasFactoresAceptaFactorConDosPreguntas() {
        Puesto puesto = puestoConCompetencia();
        Competencia competencia = puesto.getCompetencias().get(0).getCompetencia();
        Factor factor = new Factor();
        factor.setId(1L);
        factor.setNombre("FACTOR 1");
        factor.setEliminado(false);
        factor.setCompetencia(competencia);
        for (long i = 1; i <= 2; i++) {
            Pregunta pregunta = new Pregunta();
            pregunta.setId(i);
            pregunta.setEliminado(false);
            pregunta.setFactor(factor);
            factor.getPreguntas().add(pregunta);
        }
        competencia.getFactores().add(factor);
        when(puestoDAO.buscarPorId(10L)).thenReturn(puesto);

        List<String> noEvaluables = gestor.validarCompetenciasFactores(10L);

        assertTrue(noEvaluables.isEmpty());
    }

    private PuestoDTO dtoValido() {
        PuestoCompetenciaDTO competencia = new PuestoCompetenciaDTO(1L, "COMPETENCIA 1", 5.0);
        PuestoDTO dto = new PuestoDTO();
        dto.setCodigo("P001");
        dto.setNombrePuesto("ANALISTA");
        dto.setDescripcion("PUESTO DE ANALISIS");
        dto.setEmpresa("ACME");
        dto.setCompetencias(new ArrayList<>(List.of(competencia)));
        return dto;
    }

    private Empresa empresa() {
        Empresa empresa = new Empresa();
        empresa.setId(1L);
        empresa.setRazonSocial("ACME");
        empresa.setCuit("30-12345678-9");
        return empresa;
    }

    private Competencia competencia(Long id) {
        Competencia competencia = new Competencia();
        competencia.setId(id);
        competencia.setNombre("COMPETENCIA " + id);
        competencia.setEliminado(false);
        return competencia;
    }

    private Puesto puestoConCompetencia() {
        Puesto puesto = new Puesto();
        puesto.setId(10L);
        puesto.setCodigo("P001");
        puesto.setNombrePuesto("ANALISTA");
        puesto.setDescripcion("PUESTO DE ANALISIS");
        puesto.setEmpresa(empresa());
        puesto.setEliminado(false);
        PuestoCompetencia puestoCompetencia = new PuestoCompetencia();
        puestoCompetencia.setPonderacionRequerida(5.0);
        puestoCompetencia.setCompetencia(competencia(1L));
        puesto.agregarCompetencia(puestoCompetencia);
        return puesto;
    }
}
