package com.utn.deso.tp.servicios;

import com.utn.deso.tp.dao.FactorDAO;
import com.utn.deso.tp.dao.OpcionDeRespuestaDAO;
import com.utn.deso.tp.dao.PreguntasDAO;
import com.utn.deso.tp.dto.ItemRespuestaDTO;
import com.utn.deso.tp.dto.OpcionDeRespuestaDTO;
import com.utn.deso.tp.dto.PreguntaDTO;
import com.utn.deso.tp.entidad.competencias.Factor;
import com.utn.deso.tp.entidad.preguntas.ItemOpcionDeRespuesta;
import com.utn.deso.tp.entidad.preguntas.ItemsRespuesta;
import com.utn.deso.tp.entidad.preguntas.OpcionDeRespuesta;
import com.utn.deso.tp.entidad.preguntas.Pregunta;
import com.utn.deso.tp.excepciones.ReglaNegocioException;
import com.utn.deso.tp.excepciones.ValidacionException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Gestor de preguntas y opciones de respuesta: CU020 a CU024, CU021 (alta), CU022 (modificar),
 * CU023 (baja), CU029 (alta de opción), CU030 (modificar opción) y CU031 (baja de opción).
 */
@Service
public class GestorPreguntas {

    private static final double PONDERACION_TOTAL = 10.0;

    private final PreguntasDAO preguntasDAO;
    private final OpcionDeRespuestaDAO opcionDeRespuestaDAO;
    private final FactorDAO factorDAO;
    private final GestorAuditoria gestorAuditoria;

    public GestorPreguntas(PreguntasDAO preguntasDAO, OpcionDeRespuestaDAO opcionDeRespuestaDAO,
                           FactorDAO factorDAO, GestorAuditoria gestorAuditoria) {
        this.preguntasDAO = preguntasDAO;
        this.opcionDeRespuestaDAO = opcionDeRespuestaDAO;
        this.factorDAO = factorDAO;
        this.gestorAuditoria = gestorAuditoria;
    }

    /**
     * CU021, pasos 2 y 3.
     */
    @Transactional
    public void darAltaPregunta(PreguntaDTO dto) {
        validarDatosPregunta(dto, true);

        Factor factor = obtenerFactor(dto.getIdFactor());
        OpcionDeRespuesta opcion = obtenerOpcion(dto.getIdOpcionRespuesta());

        String nombre = normalizar(dto.getNombre());
        String enunciado = normalizar(dto.getEnunciado());
        // CU021, paso 2.C: la pregunta ya existe para esa competencia y factor
        if (preguntasDAO.existePregunta(nombre, enunciado, factor.getId())) {
            throw new ReglaNegocioException("La pregunta ya existe definida para esa competencia y factor");
        }

        Pregunta pregunta = new Pregunta();
        pregunta.setNombre(nombre);
        pregunta.setEnunciado(enunciado);
        pregunta.setDescripcion(normalizarOpcional(dto.getDescripcion()));
        pregunta.setEliminado(false);
        pregunta.setFactor(factor);
        cargarItems(pregunta, dto.getRespuestas(), opcion);

        factor.getPreguntas().add(pregunta);
        preguntasDAO.guardar(pregunta);
    }

    /**
     * CU022, pasos 2 y 3. Competencia y factor son de solo lectura, así que no se cambian.
     */
    @Transactional
    public void modificarPregunta(PreguntaDTO dto) {
        if (dto == null || dto.getId() == null) {
            throw new ReglaNegocioException("La pregunta no existe");
        }
        validarDatosPregunta(dto, false);

        Pregunta pregunta = obtenerPregunta(dto.getId());
        OpcionDeRespuesta opcion = obtenerOpcion(dto.getIdOpcionRespuesta());

        String nombre = normalizar(dto.getNombre());
        String enunciado = normalizar(dto.getEnunciado());
        // CU022, paso 2.C: ya existe otra pregunta con ese nombre o enunciado en el mismo factor
        boolean cambio = !Objects.equals(pregunta.getNombre(), nombre)
                || !Objects.equals(pregunta.getEnunciado(), enunciado);
        if (cambio && preguntasDAO.existePregunta(nombre, enunciado, pregunta.getFactor().getId(), pregunta.getId())) {
            throw new ReglaNegocioException("La pregunta ya existe definida para esa competencia y factor");
        }

        pregunta.setNombre(nombre);
        pregunta.setEnunciado(enunciado);
        pregunta.setDescripcion(normalizarOpcional(dto.getDescripcion()));
        pregunta.getItems().clear();
        cargarItems(pregunta, dto.getRespuestas(), opcion);

        preguntasDAO.actualizar(pregunta);
    }

    /**
     * CU023, paso 3. Baja lógica con auditoría del usuario (requerimiento especial de CU023).
     */
    @Transactional
    public void darBajaPregunta(Long id, String usuario) {
        if (id == null) {
            throw new ReglaNegocioException("Se requiere el ID de la pregunta a eliminar");
        }
        Pregunta pregunta = obtenerPregunta(id);

        preguntasDAO.eliminar(id);
        gestorAuditoria.registrarOperacion(usuario, "Baja de pregunta: " + pregunta.getNombre(), "Pregunta");
    }

    /**
     * Búsqueda de preguntas vigentes por competencia, factor y nombre (criterios opcionales).
     */
    @Transactional(readOnly = true)
    public List<PreguntaDTO> buscarPreguntas(String competencia, String factor, String nombre) {
        return preguntasDAO.buscarPorCriterio(competencia, factor, nombre).stream()
                .filter(pregunta -> !Boolean.TRUE.equals(pregunta.getEliminado()))
                .map(this::convertirADTO)
                .toList();
    }

    /**
     * CU024, pasos 2 a 4: lista las opciones vigentes cuyo nombre contiene el criterio.
     */
    @Transactional(readOnly = true)
    public List<OpcionDeRespuestaDTO> buscarOpcionesRespuesta(String nombre) {
        return opcionDeRespuestaDAO.buscarPorCriterio(nombre).stream()
                .filter(opcion -> !Boolean.TRUE.equals(opcion.getEliminado()))
                .map(this::convertirOpcionADTO)
                .sorted(Comparator.comparing(OpcionDeRespuestaDTO::getNombre,
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .toList();
    }

    /**
     * CU029, pasos 2 y 3. Alta de opción de respuesta con su lista de opciones (ItemOpcionDeRespuesta).
     */
    @Transactional
    public void darAltaOpcionRespuesta(OpcionDeRespuestaDTO dto) {
        validarDatosOpcionDeRespuesta(dto, true);

        String nombre = normalizar(dto.getNombre());
        // CU029, paso 2.B: el nombre ya existe
        boolean existeNombre = opcionDeRespuestaDAO.buscarPorCriterio(null).stream()
                .filter(o -> !Boolean.TRUE.equals(o.getEliminado()))
                .anyMatch(o -> nombre.equalsIgnoreCase(o.getNombre()));
        if (existeNombre) {
            throw new ReglaNegocioException("El nombre ya existe");
        }

        OpcionDeRespuesta opcion = new OpcionDeRespuesta();
        opcion.setNombre(nombre);
        opcion.setDescripcion(normalizar(dto.getDescripcion()));
        opcion.setEliminado(false);
        for (ItemRespuestaDTO itemDto : dto.getItems()) {
            opcion.agregarItem(new ItemOpcionDeRespuesta(itemDto.getOrden(), normalizar(itemDto.getDescripcion())));
        }
        opcionDeRespuestaDAO.guardar(opcion);
    }

    /**
     * CU030, pasos 2 y 3. El nombre es de solo lectura y no se agregan ni quitan opciones:
     * solo cambian la descripción de la opción y las descripciones de sus items, por orden.
     */
    @Transactional
    public void modificarOpcionRespuesta(OpcionDeRespuestaDTO dto) {
        if (dto == null || dto.getId() == null) {
            throw new ReglaNegocioException("La opción de respuesta no existe");
        }
        validarDatosOpcionDeRespuesta(dto, false);

        OpcionDeRespuesta opcion = obtenerOpcion(dto.getId());
        if (dto.getItems().size() != opcion.getItems().size()) {
            throw new ValidacionException(List.of("No se pueden agregar ni quitar opciones de respuesta"));
        }
        opcion.setDescripcion(normalizar(dto.getDescripcion()));
        for (ItemRespuestaDTO itemDto : dto.getItems()) {
            ItemOpcionDeRespuesta item = opcion.getItems().stream()
                    .filter(i -> Objects.equals(i.getOrden(), itemDto.getOrden()))
                    .findFirst()
                    .orElseThrow(() -> new ValidacionException(List.of(
                            "No se pueden agregar ni quitar opciones de respuesta")));
            item.setDescripcion(normalizar(itemDto.getDescripcion()));
        }
        opcionDeRespuestaDAO.actualizar(opcion);
    }

    /**
     * CU031, pasos 2 y 3. Baja lógica con auditoría del usuario (requerimiento especial de CU031).
     */
    @Transactional
    public void darBajaOpcionRespuesta(Long id, String usuario) {
        if (id == null) {
            throw new ReglaNegocioException("Se requiere el ID de la opción de respuesta a eliminar");
        }
        OpcionDeRespuesta opcion = obtenerOpcion(id);

        // CU031, paso 2.A: la opción no puede estar en uso
        if (Boolean.TRUE.equals(opcionDeRespuestaDAO.estaEnUso(id))) {
            throw new ReglaNegocioException("La opción de respuesta " + opcion.getNombre()
                    + " está siendo usada en la base de datos y no puede eliminarse");
        }

        opcionDeRespuestaDAO.eliminar(id);
        gestorAuditoria.registrarOperacion(usuario, "Baja de opción de respuesta: " + opcion.getNombre(),
                "OpcionDeRespuesta");
    }

    private Factor obtenerFactor(Long idFactor) {
        Factor factor = idFactor == null ? null : factorDAO.buscarPorId(idFactor);
        if (factor == null || Boolean.TRUE.equals(factor.getEliminado())) {
            throw new ReglaNegocioException("El factor no existe o ha sido eliminado");
        }
        return factor;
    }

    private OpcionDeRespuesta obtenerOpcion(Long idOpcion) {
        OpcionDeRespuesta opcion = idOpcion == null ? null : opcionDeRespuestaDAO.buscarPorId(idOpcion);
        if (opcion == null || Boolean.TRUE.equals(opcion.getEliminado())) {
            throw new ReglaNegocioException("La opción de respuesta no existe o ha sido eliminada");
        }
        return opcion;
    }

    private Pregunta obtenerPregunta(Long id) {
        Pregunta pregunta = preguntasDAO.buscarPorId(id);
        if (pregunta == null || Boolean.TRUE.equals(pregunta.getEliminado())) {
            throw new ReglaNegocioException("La pregunta no existe o ha sido eliminada");
        }
        return pregunta;
    }

    /**
     * CU021, paso 1 (grilla): orden y descripción salen de la opción de respuesta (solo lectura),
     * y la ponderación la carga el actor (editable). Cada orden de la opción debe tener su ponderación.
     */
    private void cargarItems(Pregunta pregunta, List<ItemRespuestaDTO> respuestas, OpcionDeRespuesta opcion) {
        List<String> errores = new ArrayList<>();
        for (ItemOpcionDeRespuesta itemOpcion : opcion.getItems()) {
            ItemRespuestaDTO ponderado = respuestas.stream()
                    .filter(r -> Objects.equals(r.getOrden(), itemOpcion.getOrden()))
                    .findFirst()
                    .orElse(null);
            if (ponderado == null || ponderado.getPonderacion() == null) {
                errores.add("Falta la ponderación de la opción " + itemOpcion.getOrden()
                        + " (" + itemOpcion.getDescripcion() + ")");
                continue;
            }
            ItemsRespuesta item = new ItemsRespuesta();
            item.setOrden(itemOpcion.getOrden());
            item.setDescripcion(itemOpcion.getDescripcion());
            item.setPonderacion(ponderado.getPonderacion());
            item.setOpcionDeRespuesta(opcion);
            pregunta.agregarItemRespuesta(item);
        }
        if (!errores.isEmpty()) {
            throw new ValidacionException(errores);
        }
    }

    // CU021 y CU022, paso 2.A: se informan TODAS las omisiones; ponderaciones en 0 o positivas y suma 10
    private void validarDatosPregunta(PreguntaDTO dto, boolean esAlta) {
        if (dto == null) {
            throw new ValidacionException(List.of("Los datos de la pregunta son obligatorios"));
        }
        List<String> errores = new ArrayList<>();
        if (esAlta && dto.getIdFactor() == null) {
            errores.add("El campo Factor es obligatorio");
        }
        if (esVacio(dto.getNombre())) {
            errores.add("El campo Nombre de Pregunta es obligatorio");
        }
        if (esVacio(dto.getEnunciado())) {
            errores.add("El campo Pregunta es obligatorio");
        }
        if (dto.getIdOpcionRespuesta() == null) {
            errores.add("El campo Opción de Respuesta es obligatorio");
        }
        if (dto.getRespuestas() == null || dto.getRespuestas().isEmpty()) {
            errores.add("Debe cargar las ponderaciones de la opción de respuesta");
        } else {
            if (dto.getRespuestas().stream().anyMatch(r -> r.getPonderacion() == null || r.getPonderacion() < 0)) {
                errores.add("Las ponderaciones deben ser mayores o iguales a 0");
            } else {
                double suma = dto.getRespuestas().stream().mapToDouble(ItemRespuestaDTO::getPonderacion).sum();
                if (Math.abs(suma - PONDERACION_TOTAL) > 0.001) {
                    errores.add("Las ponderaciones de las respuestas deben sumar exactamente 10 puntos");
                }
            }
        }
        if (!errores.isEmpty()) {
            throw new ValidacionException(errores);
        }
    }

    // CU029 y CU030, paso 2.A y 2.C: datos obligatorios y descripciones no repetidas
    private void validarDatosOpcionDeRespuesta(OpcionDeRespuestaDTO dto, boolean esAlta) {
        if (dto == null) {
            throw new ValidacionException(List.of("Los datos de la opción de respuesta son obligatorios"));
        }
        List<String> errores = new ArrayList<>();
        if (esAlta && esVacio(dto.getNombre())) {
            errores.add("El campo Nombre es obligatorio");
        }
        if (esVacio(dto.getDescripcion())) {
            errores.add("El campo Descripción es obligatorio");
        }
        if (dto.getItems() == null || dto.getItems().isEmpty()) {
            errores.add("Debe cargar al menos una opción");
        } else {
            List<ItemRespuestaDTO> ordenados = dto.getItems().stream()
                    .sorted(Comparator.comparing(ItemRespuestaDTO::getOrden,
                            Comparator.nullsLast(Comparator.naturalOrder())))
                    .toList();
            List<String> vistas = new ArrayList<>();
            for (int i = 0; i < ordenados.size(); i++) {
                ItemRespuestaDTO item = ordenados.get(i);
                if (item.getOrden() == null || item.getOrden() != i + 1) {
                    errores.add("El Orden de visualización debe ser consecutivo comenzando en 1");
                    break;
                }
            }
            for (ItemRespuestaDTO item : dto.getItems()) {
                if (esVacio(item.getDescripcion())) {
                    errores.add("Todas las opciones deben tener descripción");
                    break;
                }
                String descripcion = normalizar(item.getDescripcion());
                if (vistas.contains(descripcion)) {
                    errores.add("La descripción '" + descripcion + "' está repetida en la opción de respuesta");
                    break;
                }
                vistas.add(descripcion);
            }
        }
        if (!errores.isEmpty()) {
            throw new ValidacionException(errores);
        }
    }

    private OpcionDeRespuestaDTO convertirOpcionADTO(OpcionDeRespuesta opcion) {
        OpcionDeRespuestaDTO dto = new OpcionDeRespuestaDTO();
        dto.setId(opcion.getId());
        dto.setNombre(opcion.getNombre());
        dto.setDescripcion(opcion.getDescripcion());
        dto.setItems(opcion.getItems().stream()
                .sorted(Comparator.comparing(ItemOpcionDeRespuesta::getOrden,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .map(item -> new ItemRespuestaDTO(item.getId(), item.getOrden(), item.getDescripcion(), null))
                .toList());
        return dto;
    }

    private PreguntaDTO convertirADTO(Pregunta pregunta) {
        PreguntaDTO dto = new PreguntaDTO();
        dto.setId(pregunta.getId());
        dto.setNombre(pregunta.getNombre());
        dto.setEnunciado(pregunta.getEnunciado());
        dto.setDescripcion(pregunta.getDescripcion());
        if (pregunta.getFactor() != null) {
            dto.setIdFactor(pregunta.getFactor().getId());
            dto.setNombreFactor(pregunta.getFactor().getNombre());
            if (pregunta.getFactor().getCompetencia() != null) {
                dto.setNombreCompetencia(pregunta.getFactor().getCompetencia().getNombre());
            }
        }
        dto.setRespuestas(pregunta.getItems().stream()
                .sorted(Comparator.comparing(ItemsRespuesta::getOrden, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(item -> {
                    ItemRespuestaDTO itemDto = new ItemRespuestaDTO();
                    itemDto.setId(item.getId());
                    itemDto.setOrden(item.getOrden());
                    itemDto.setDescripcion(item.getDescripcion());
                    itemDto.setPonderacion(item.getPonderacion());
                    return itemDto;
                })
                .toList());
        return dto;
    }

    private boolean esVacio(String valor) {
        return valor == null || valor.isBlank();
    }

    // CU021 a CU030: el ingreso de datos literales es siempre en mayúsculas
    private String normalizar(String valor) {
        return valor == null ? "" : valor.trim().toUpperCase(Locale.ROOT);
    }

    private String normalizarOpcional(String valor) {
        return esVacio(valor) ? null : normalizar(valor);
    }
}
