package com.utn.deso.tp.servicios;

import com.utn.deso.tp.dao.CandidatosDAO;
import com.utn.deso.tp.dto.ResultadoImportacionDTO;
import com.utn.deso.tp.entidad.usuariosycandidatos.Candidato;
import com.utn.deso.tp.excepciones.ValidacionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GestorCandidatosTest {

    private static final String ENCABEZADO = "Nro candidato;Apellido;Nombre;Nro documento;Tipo documento;"
            + "Fecha de nacimiento;Género;Nacionalidad;Email;Escolaridad;Eliminado";

    @Mock
    private CandidatosDAO candidatosDAO;

    @TempDir
    Path directorio;

    private GestorCandidatos gestor;

    @BeforeEach
    void setUp() {
        gestor = new GestorCandidatos(candidatosDAO);
    }

    @Test
    void importarCreaCandidatosNuevosYActualizaLosExistentes() throws IOException {
        Path archivo = escribir(
                ENCABEZADO,
                "C001;PEREZ;JUAN;30111222;DNI;1985-05-12;M;ARGENTINA;juan@example.com;UNIVERSITARIO;False",
                "C002;GOMEZ;ANA;30111333;DNI;1990-01-01;H;ARGENTINA;ana@example.com;TERCIARIO;False");
        when(candidatosDAO.buscarPorId("C001")).thenReturn(new Candidato());
        when(candidatosDAO.buscarPorId("C002")).thenReturn(null);

        ResultadoImportacionDTO resultado = gestor.importarCandidatos(archivo.toString());

        assertEquals(1, resultado.getCandidatosCreados());
        assertEquals(1, resultado.getCandidatosActualizados());
        assertEquals(0, resultado.getCandidatosEliminados());
        verify(candidatosDAO).actualizar(any(Candidato.class));
        verify(candidatosDAO).guardar(any(Candidato.class));
    }

    @Test
    void importarDesdeInputStreamCreaElCandidato() {
        String contenido = ENCABEZADO + "\n"
                + "C003;LOPEZ;ANA;30999888;DNI;1992-02-02;M;ARGENTINA;ana@example.com;UNIVERSITARIO;False";
        ByteArrayInputStream entrada = new ByteArrayInputStream(contenido.getBytes(StandardCharsets.UTF_8));
        when(candidatosDAO.buscarPorId("C003")).thenReturn(null);

        ResultadoImportacionDTO resultado = gestor.importarCandidatos(entrada);

        assertEquals(1, resultado.getCandidatosCreados());
        verify(candidatosDAO).guardar(any(Candidato.class));
    }

    @Test
    void importarMarcaComoEliminadosLosCandidatosConEliminadoTrue() throws IOException {
        Path archivo = escribir(
                ENCABEZADO,
                "C001;PEREZ;JUAN;30111222;DNI;1985-05-12;M;ARGENTINA;juan@example.com;UNIVERSITARIO;True");
        when(candidatosDAO.buscarPorId("C001")).thenReturn(new Candidato());

        ResultadoImportacionDTO resultado = gestor.importarCandidatos(archivo.toString());

        assertEquals(1, resultado.getCandidatosEliminados());
        assertEquals(0, resultado.getCandidatosActualizados());
    }

    @Test
    void importarNoEscribeNadaSiUnaFilaEsInvalida() throws IOException {
        Path archivo = escribir(
                ENCABEZADO,
                "C001;PEREZ;JUAN;30111222;DNI;1985-05-12;M;ARGENTINA;juan@example.com;UNIVERSITARIO;False",
                "C002;GOMEZ;ANA;30111333;XX;1990-01-01;H;ARGENTINA;ana@example.com;TERCIARIO;False");

        ValidacionException excepcion = assertThrows(ValidacionException.class,
                () -> gestor.importarCandidatos(archivo.toString()));

        assertEquals("Fila 3: Tipo documento inválido: XX (DNI, LE, LC, PP)", excepcion.getErrores().get(0));
        verify(candidatosDAO, never()).guardar(any());
        verify(candidatosDAO, never()).actualizar(any());
    }

    @Test
    void importarRechazaArchivoSinLaColumnaEliminado() throws IOException {
        Path archivo = escribir("Nro candidato;Apellido;Nombre;Nro documento;Tipo documento;Fecha de nacimiento;"
                + "Género;Nacionalidad;Email;Escolaridad");

        ValidacionException excepcion = assertThrows(ValidacionException.class,
                () -> gestor.importarCandidatos(archivo.toString()));

        assertEquals("Faltan columnas en el archivo: Eliminado", excepcion.getErrores().get(0));
    }

    private Path escribir(String... lineas) throws IOException {
        Path archivo = directorio.resolve("candidatos.csv");
        Files.write(archivo, String.join("\n", lineas).getBytes(StandardCharsets.UTF_8));
        return archivo;
    }
}
