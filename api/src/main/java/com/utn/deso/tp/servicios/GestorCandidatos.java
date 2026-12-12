package com.utn.deso.tp.servicios;

import com.utn.deso.tp.dao.CandidatosDAO;
import com.utn.deso.tp.dto.CandidatoDTO;
import com.utn.deso.tp.dto.ResultadoImportacionDTO;
import com.utn.deso.tp.entidad.usuariosycandidatos.Candidato;
import com.utn.deso.tp.excepciones.ReglaNegocioException;
import com.utn.deso.tp.excepciones.ValidacionException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class GestorCandidatos {

    private static final String SEPARADOR = ";";
    private static final List<String> COLUMNAS = List.of("Nro candidato", "Apellido", "Nombre", "Nro documento",
            "Tipo documento", "Fecha de nacimiento", "Género", "Nacionalidad", "Email", "Escolaridad", "Eliminado");
    private static final Set<String> TIPOS_DOCUMENTO = Set.of("DNI", "LE", "LC", "PP");

    private final CandidatosDAO candidatosDAO;

    public GestorCandidatos(CandidatosDAO candidatosDAO) {
        this.candidatosDAO = candidatosDAO;
    }

    public List<CandidatoDTO> buscarCandidatos(String apellido, String nombre, String nroCandidato) {
        return candidatosDAO.buscarCandidatos(apellido, nombre, nroCandidato).stream()
                .map(candidato -> {
                    CandidatoDTO dto = new CandidatoDTO();
                    dto.setNroCandidato(candidato.getNroCandidato());
                    dto.setApellido(candidato.getApellido());
                    dto.setNombre(candidato.getNombre());
                    dto.setTipoDocumento(candidato.getTipoDocumento());
                    dto.setNroDocumento(candidato.getNroDocumento());
                    dto.setFechaNacimiento(candidato.getFechaNacimiento());
                    dto.setGenero(candidato.getGenero());
                    dto.setNacionalidad(candidato.getNacionalidad());
                    dto.setEmail(candidato.getEmail());
                    return dto;
                })
                .toList();
    }

    /**
     * CU006, paso 4. Valida todo el archivo antes de escribir: si hay una fila inválida no se importa nada.
     * La clave única es el nro de candidato: si existe se actualiza, si no se crea.
     */
    @Transactional
    public ResultadoImportacionDTO importarCandidatos(String rutaArchivo) {
        try (InputStream entrada = Files.newInputStream(Path.of(rutaArchivo))) {
            return importarCandidatos(entrada);
        } catch (IOException e) {
            throw new ReglaNegocioException("No se pudo leer el archivo " + rutaArchivo);
        }
    }

    /**
     * Variante para la importación multipart desde el navegador.
     */
    @Transactional
    public ResultadoImportacionDTO importarCandidatos(InputStream entrada) {
        List<String> lineas = leerLineas(entrada);
        if (lineas.isEmpty()) {
            throw new ValidacionException(List.of("El archivo no tiene encabezados"));
        }
        Map<String, Integer> indices = indicesDeColumnas(lineas.get(0));

        List<Candidato> candidatos = new ArrayList<>();
        List<Boolean> eliminados = new ArrayList<>();
        List<String> errores = new ArrayList<>();
        for (int i = 1; i < lineas.size(); i++) {
            String linea = lineas.get(i);
            if (linea.isBlank()) {
                continue;
            }
            try {
                candidatos.add(parsearFila(linea, indices));
                eliminados.add(Boolean.parseBoolean(celda(linea, indices, "Eliminado")));
            } catch (IllegalArgumentException e) {
                errores.add("Fila " + (i + 1) + ": " + e.getMessage());
            }
        }
        if (!errores.isEmpty()) {
            throw new ValidacionException(errores);
        }

        ResultadoImportacionDTO resultado = new ResultadoImportacionDTO(0, 0, 0);
        for (int i = 0; i < candidatos.size(); i++) {
            Candidato candidato = candidatos.get(i);
            boolean eliminado = eliminados.get(i);
            Candidato existente = candidatosDAO.buscarPorId(candidato.getNroCandidato());
            if (existente == null) {
                candidatosDAO.guardar(candidato);
            } else {
                existente.setApellido(candidato.getApellido());
                existente.setNombre(candidato.getNombre());
                existente.setTipoDocumento(candidato.getTipoDocumento());
                existente.setNroDocumento(candidato.getNroDocumento());
                existente.setFechaNacimiento(candidato.getFechaNacimiento());
                existente.setGenero(candidato.getGenero());
                existente.setNacionalidad(candidato.getNacionalidad());
                existente.setEmail(candidato.getEmail());
                existente.setEscolaridad(candidato.getEscolaridad());
                existente.setEliminado(eliminado);
                candidatosDAO.actualizar(existente);
            }
            if (eliminado) {
                resultado.setCandidatosEliminados(resultado.getCandidatosEliminados() + 1);
            } else if (existente == null) {
                resultado.setCandidatosCreados(resultado.getCandidatosCreados() + 1);
            } else {
                resultado.setCandidatosActualizados(resultado.getCandidatosActualizados() + 1);
            }
        }
        return resultado;
    }

    private List<String> leerLineas(InputStream entrada) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(entrada, StandardCharsets.UTF_8))) {
            return reader.lines().toList();
        } catch (IOException e) {
            throw new ReglaNegocioException("No se pudo leer el archivo");
        }
    }

    private Map<String, Integer> indicesDeColumnas(String encabezado) {
        List<String> nombres = List.of(encabezado.split(SEPARADOR, -1)).stream().map(String::trim).toList();
        List<String> faltantes = COLUMNAS.stream().filter(c -> !nombres.contains(c)).toList();
        if (!faltantes.isEmpty()) {
            throw new ValidacionException(List.of("Faltan columnas en el archivo: " + String.join(", ", faltantes)));
        }
        Map<String, Integer> indices = new java.util.HashMap<>();
        for (String columna : COLUMNAS) {
            indices.put(columna, nombres.indexOf(columna));
        }
        return indices;
    }

    private Candidato parsearFila(String linea, Map<String, Integer> indices) {
        Candidato candidato = new Candidato();
        candidato.setNroCandidato(obligatoria(linea, indices, "Nro candidato"));
        candidato.setApellido(obligatoria(linea, indices, "Apellido"));
        candidato.setNombre(obligatoria(linea, indices, "Nombre"));
        candidato.setNroDocumento(obligatoria(linea, indices, "Nro documento"));

        String tipo = obligatoria(linea, indices, "Tipo documento");
        if (!TIPOS_DOCUMENTO.contains(tipo)) {
            throw new IllegalArgumentException("Tipo documento inválido: " + tipo + " (DNI, LE, LC, PP)");
        }
        candidato.setTipoDocumento(tipo);

        String fecha = celda(linea, indices, "Fecha de nacimiento");
        try {
            candidato.setFechaNacimiento(fecha.isEmpty() ? null : LocalDate.parse(fecha));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Fecha de nacimiento inválida: " + fecha + " (aaaa-mm-dd)");
        }

        String genero = celda(linea, indices, "Género");
        if (!genero.isEmpty() && !genero.equals("H") && !genero.equals("M")) {
            throw new IllegalArgumentException("Género inválido: " + genero + " (H/M)");
        }
        candidato.setGenero(genero.isEmpty() ? null : genero);
        candidato.setNacionalidad(celda(linea, indices, "Nacionalidad"));
        candidato.setEmail(celda(linea, indices, "Email"));
        candidato.setEscolaridad(celda(linea, indices, "Escolaridad"));
        candidato.setEliminado(Boolean.parseBoolean(celda(linea, indices, "Eliminado")));
        return candidato;
    }

    private String obligatoria(String linea, Map<String, Integer> indices, String columna) {
        String valor = celda(linea, indices, columna);
        if (valor.isEmpty()) {
            throw new IllegalArgumentException("Falta " + columna);
        }
        return valor;
    }

    private String celda(String linea, Map<String, Integer> indices, String columna) {
        String[] partes = linea.split(SEPARADOR, -1);
        int indice = indices.get(columna);
        return indice < partes.length ? partes[indice].trim() : "";
    }
}
