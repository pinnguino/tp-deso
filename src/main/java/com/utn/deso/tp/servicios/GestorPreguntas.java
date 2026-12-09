package com.utn.deso.tp.servicios;

import com.utn.deso.tp.dao.FactorDAO;
import com.utn.deso.tp.dao.OpcionDeRespuestaDAO;
import com.utn.deso.tp.dao.PreguntasDAO;
import com.utn.deso.tp.dto.ItemRespuestaDTO;
import com.utn.deso.tp.dto.OpcionDeRespuestaDTO;
import com.utn.deso.tp.dto.PreguntaDTO;
import com.utn.deso.tp.entidad.competencias.Factor;
import com.utn.deso.tp.entidad.preguntas.ItemsRespuesta;
import com.utn.deso.tp.entidad.preguntas.OpcionDeRespuesta;
import com.utn.deso.tp.entidad.preguntas.Pregunta;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class GestorPreguntas {
    private final PreguntasDAO preguntasDAO;
    private final OpcionDeRespuestaDAO opcionDeRespuestaDAO;
    private final FactorDAO factorDAO;

    public GestorPreguntas(PreguntasDAO preguntasDAO, OpcionDeRespuestaDAO opcionDeRespuestaDAO, FactorDAO factorDAO) {
        this.preguntasDAO = preguntasDAO;
        this.opcionDeRespuestaDAO = opcionDeRespuestaDAO;
        this.factorDAO = factorDAO;
    }
    //private final GestorAuditoria ()

    public void darAltaPregunta(PreguntaDTO dto){
        validarDatosPregunta(dto, true);
        //esto checkea q el dto traiga todo lo necesario para crear la pregunta

        Factor factor=factorDAO.buscarPorId(dto.getIdFactor());
        //del dto q me pasaron llego hasta el factor real usadndo el id, agrega el metodo

        if(factor==null || Boolean.TRUE.equals(factor.getEliminado())){
            throw new IllegalArgumentException("El factor no existe o ha sido eliminado");
        }

        OpcionDeRespuesta opcion= opcionDeRespuestaDAO.buscarPorId(dto.getIdOpcionDeRespuesta());
        if(opcion==null || Boolean.TRUE.equals(opcion.getEliminado())) {
            throw new IllegalArgumentException("La opcion de respuesta no existe o ha sido eliminada");
        }

        String nombreUpper= dto.getNombre().trim().toUpperCase();
        String enunciadoUpper= dto.getEnunciado().trim().toUpperCase();

        if (preguntasDAO.existePregunta(nombreUpper, enunciadoUpper, factor.getId())){
            throw new IllegalArgumentException("Esta pregunta ya existe");
        }

        //si pasa todas las verificaciones (eciste el factor, existe la opcion de respuesta y no está esta pregunta en la base) pasa a crear la pregunta

        Pregunta nuevaPregunta= new Pregunta();
        nuevaPregunta.setNombre(nombreUpper);
        nuevaPregunta.setEnunciado(enunciadoUpper);
        nuevaPregunta.setDescripcion(dto.getDescripcion() != null ? dto.getDescripcion().trim().toUpperCase(): null);
        nuevaPregunta.setEliminado(false);

        for(ItemRespuestaDTO itemDto: dto.getRespuestas()){ //respuestas en la lista de itemsRespuesta q viene en preguntadDTO
            ItemsRespuesta item= new ItemsRespuesta(); //x cada uno creo una nueva entidad en mi dominio y
            item.setOrden(itemDto.getOrden());
            item.setDescripcion(itemDto.getDescripcion().trim().toUpperCase());
            item.setPonderacion(itemDto.getPonderacion());
            item.setOpcionDeRespuesta(opcion);
            nuevaPregunta.agregarItemRespuesta(item); //agrego cada entidad en la lista d mi nueva pregunta
        }

        //persisitencia y asociación al factor

        factor.getPreguntas().add(nuevaPregunta); //cada factor tiene una lista d preguntas asociada
        preguntasDAO.guardar(nuevaPregunta); //guardo la pregunta
        factorDAO.actualizar(factor); //actulizo el factor

    }

    void modificarPregunta(PreguntaDTO dto){

        if(dto==null || dto.getId()==null){
            throw new IllegalArgumentException("Para modificar la pregunta es necesario su ID");
        }
        validarDatosPregunta(dto, false);

        Factor factor=factorDAO.buscarPorId(dto.getIdFactor());
        //del dto q me pasaron llego hasta el factor real usadndo el id, agrega el metodo
        if(factor==null || Boolean.TRUE.equals(factor.getEliminado())){
            throw new IllegalArgumentException("El factor no existe o ha sido eliminado");
        }

        Pregunta pregunta= preguntasDAO.buscarPorId(dto.getId());

        if(pregunta==null || Boolean.TRUE.equals(pregunta.getEliminado())){
            throw new IllegalArgumentException("La pregunta que se desea modificar has sido elimindo");
        }
        OpcionDeRespuesta opcion= opcionDeRespuestaDAO.buscarPorId(dto.getIdOpcionDeRespuesta());
        if (opcion==null || Boolean.TRUE.equals(opcion.getEliminado())){
            throw new IllegalArgumentException("La opcion de respuesta seleccionada no existe");
        }
        //si se cambió el nombre o el enunciado lo pasa a mayuscula
        String nombreUpper= dto.getNombre().trim().toUpperCase();
        String enunciadoUpper= dto.getEnunciado().trim().toUpperCase();

        boolean cambioNombreOEnunciado= !pregunta.getNombre().equalsIgnoreCase(nombreUpper) || !pregunta.getEnunciado().equalsIgnoreCase(enunciadoUpper);

        if (cambioNombreOEnunciado && dto.getIdFactor()!=null && preguntasDAO.existePregunta(nombreUpper,enunciadoUpper,dto.getIdFactor())){
            throw new IllegalArgumentException("Ya existe otra pregunta con ese nombre o enunciado para este factor. ");
        }

        //primero checkea si se cambio el nombre o el enunciado (si no lo hizo ya saltea el if ), despues si SI s cambio revisa q haya un id valido, despues busca en la bd si ya existe una pregunta con este nuevo nombre y este enunciado


        //actualixa los datos reemplazando los items d respuesta

        pregunta.setNombre(nombreUpper);
        pregunta.setEnunciado(enunciadoUpper);
        pregunta.setDescripcion(dto.getDescripcion()!= null ? dto.getDescripcion().trim().toUpperCase():null);
        //esto es como un if/else si la descripcion es distinta d null la recorta y pasa a mayuscula, sino (despues d :)  devuelve null
        // s hace asi pq ni viene null desde el formulario y se lo intenta recortar (trim) va a tirar excepcion


        pregunta.getItems().clear();
        for (ItemRespuestaDTO itemDto: dto.getRespuestas()) {
            ItemsRespuesta item = new ItemsRespuesta();
            item.setOrden(itemDto.getOrden());
            item.setPonderacion(itemDto.getPonderacion());
            item.setDescripcion(itemDto.getDescripcion().trim().toUpperCase());
            item.setOpcionDeRespuesta(opcion);
            pregunta.agregarItemRespuesta(item);
        }

        preguntasDAO.guardar(pregunta);

        }

        void darBajaPregunta (Long id, String usuario) {
        //primer verifico el id y usuario
            if(id==null){
                throw new IllegalArgumentException("Se requiere el ID de la pregunta a eliminar");
            }
            if (usuario==null || usuario.isBlank()){
                throw new IllegalArgumentException("Se requiere el usuario para registrar la auditoria");
            }
            Pregunta preguntaAEliminar= preguntasDAO.buscarPorId(id);

            if (preguntaAEliminar==null || Boolean.TRUE.equals(preguntaAEliminar.getEliminado())){
                throw new IllegalArgumentException("No existe esta pregunta");
            }

            //baja logica
            preguntasDAO.eliminar(id);
            preguntasDAO.actualizar(preguntaAEliminar);

            //generar registro d auditoria.

            //gestorAuditoria.registrarOperacion(usuario, "ELIMINAR", "Pregunta" + preguntaAEliminar.getNombre());
        }

        List <PreguntaDTO> buscarPreguntas(String competencia, String factor, String nombre){
             List<Pregunta> lista= preguntasDAO.buscarPorCriterio(competencia,factor,nombre); //lista d entidades Pregunta

            //para procesar 1 x 1, filtra para dejar pasr solo las q no estan eliminadas
             return lista.stream()
                     .filter(p-> !Boolean.TRUE.equals(p.getEliminado()))
                     .map(p->convertirPreguntaADTO(p, competencia, factor))  //toma cada pregunta q paso el filtro y s pasa a un metodo auxiliar q esta abajo para transformarlas en dtos.
                     .toList(); //
        }




        private PreguntaDTO convertirPreguntaADTO(Pregunta pregunta, String competencia, String factor){
               PreguntaDTO dto= new PreguntaDTO();
               dto.setId(pregunta.getId());
               dto.setNombreCompetencia(competencia);
               dto.setNombreFactor(factor);
               dto.setEnunciado(pregunta.getEnunciado());
               dto.setDescripcion(pregunta.getDescripcion());

               if (pregunta.getItems()!=null){ //si la lista d items no esta vacia
                   List <ItemRespuestaDTO> itemsDTO=pregunta.getItems().stream()  //abre flujo sobre la lista d ItesRespuesta
                           .sorted(Comparator.comparingInt(ItemsRespuesta::getOrden)) //ordena las opciones d respuesta d menor a mayor segun Orden.
                           .map(item-> {
                               ItemRespuestaDTO itemDto= new ItemRespuestaDTO(); //por cada item q pasa  crea un itemRespuestaDTO vacio
                               itemDto.setId(item.getId());
                               itemDto.setOrden(item.getOrden());
                               itemDto.setDescripcion(item.getDescripcion());
                               itemDto.setPonderacion(item.getPonderacion());
                               return itemDto; //devuelve el itemDTO ha armado al flujo
                           }).toList(); //guarda todos los itemsDTO en la lista itemsDTO
                   dto.setRespuestas(itemsDTO); //mete la lista de itemsDTo en el preguntaDTO

               }
               return dto; //devuelve el preguntaDTO ya armado
        }

        void darAltaOpcionRespuesta (OpcionDeRespuestaDTO dto){
             //primero valido los datos
            validarDatosOpcionDeRespuesta(dto, true); //metodo aux q verifica nombre, descripcion y la lista d items no vacia

            String nombreUpper= dto.getNombre().trim().toUpperCase();
            boolean existeNombre=opcionDeRespuestaDAO.buscarPorCriterio(null).stream()
                    .filter(o->!Boolean.TRUE.equals(o.getEliminado()))
                    .anyMatch(o->o.getNombre().equalsIgnoreCase(nombreUpper));

            if(existeNombre){
                throw new IllegalArgumentException("Ya existe una opcion de respuesta con ese nombre");
            }
            //crear la opcion y guardarla

            OpcionDeRespuesta nuevaOpcion= new OpcionDeRespuesta();
            nuevaOpcion.setNombre(nombreUpper);
            nuevaOpcion.setDescripcion(dto.getDescripcion().trim().toUpperCase());
            nuevaOpcion.setEliminado(false);
            opcionDeRespuestaDAO.guardar(nuevaOpcion);
        }

        void modificarOpcionDeRespuesta (OpcionDeRespuestaDTO dto){
            if(dto==null || dto.getId()==null){
                throw new IllegalArgumentException("Para modificar la opcion de respuesta es necesario su ID");
            }
            validarDatosOpcionDeRespuesta(dto, false);

            //busco la opcion de respuesta en el dao para ver si existe y esta activa.

            OpcionDeRespuesta opcion= opcionDeRespuestaDAO.buscarPorId(dto.getId());

            if (opcion==null || Boolean.TRUE.equals(opcion.getEliminado())){
                throw new IllegalArgumentException("Esta opcion de pregunta no existe o ha sido eliminada");
            }

            opcion.setDescripcion(dto.getDescripcion().trim().toUpperCase());


            opcionDeRespuestaDAO.actualizar(opcion); //guarda los cambios

    }

    public void darBajaOpcionRespuesta(Long id){
        if(id==null) {
            throw new IllegalArgumentException("Se requiere el ID de la pregunta a eliminar");
        }

        OpcionDeRespuesta opcionAEliminar= opcionDeRespuestaDAO.buscarPorId(id);

        if (opcionAEliminar==null || Boolean.TRUE.equals(opcionAEliminar.getEliminado())){
            throw new IllegalArgumentException("No existe esta opcion de respuesta");
        }

        //verificar q no este en uso
        if (Boolean.TRUE.equals(opcionDeRespuestaDAO.estaEnUso(id))){
            throw new IllegalArgumentException("No se puede eliminar porque esta opcion de respuesta está en uso. ");
        }

        //baja logica
        opcionDeRespuestaDAO.eliminar(id);
    }



    private void validarDatosOpcionDeRespuesta(OpcionDeRespuestaDTO dto, boolean esAlta) {
        if (dto == null
                || (esAlta && (dto.getNombre() == null || dto.getNombre().isBlank()))
                || dto.getDescripcion() == null || dto.getDescripcion().isBlank()
                || dto.getItems() == null || dto.getItems().isEmpty()) {
            throw new IllegalArgumentException("Todos los campos de la opción de respuesta son obligatorios.");
        }

        List<ItemRespuestaDTO> ordenados = dto.getItems().stream()
                .sorted(Comparator.comparingInt(ItemRespuestaDTO::getOrden))
                .toList();

        Set<String> descripcionesVistas = new HashSet<>();
        for (int i = 0; i < ordenados.size(); i++) {
            ItemRespuestaDTO item = ordenados.get(i);
            if (item.getOrden() == null || item.getOrden() != (i + 1)) {
                throw new IllegalArgumentException("El orden de visualización debe ser consecutivo comenzando en 1.");
            }
            if (item.getDescripcion() == null || item.getDescripcion().isBlank()) {
                throw new IllegalArgumentException("Todas las opciones deben tener descripción.");
            }
            String descUpper = item.getDescripcion().trim().toUpperCase();
            if (!descripcionesVistas.add(descUpper)) {
                throw new IllegalArgumentException("La descripción '" + descUpper + "' está repetida en la opción de respuesta.");
            }
        }
    }

    private void validarDatosPregunta(PreguntaDTO dto, boolean esAlta) {
        if (dto == null
                || (esAlta && dto.getIdFactor() == null)
                || dto.getIdOpcionDeRespuesta() == null
                || dto.getNombre() == null || dto.getNombre().isBlank()
                || dto.getEnunciado() == null || dto.getEnunciado().isBlank()
                || dto.getRespuestas() == null || dto.getRespuestas().isEmpty()) {
                throw new IllegalArgumentException("Faltan datos obligatorios para la pregunta.");
            }

        boolean hayNegativas = dto.getRespuestas().stream()
                .anyMatch(r -> r.getPonderacion() == null || r.getPonderacion() < 0);
            if (hayNegativas) {
                throw new IllegalArgumentException("Las ponderaciones deben ser mayores o iguales a 0.");
            }
            double sumaPonderaciones = dto.getRespuestas().stream()
                    .mapToDouble(ItemRespuestaDTO::getPonderacion)
                    .sum();

            if (Math.abs(sumaPonderaciones - 10.0) > 0.001) {
                throw new IllegalArgumentException("Las ponderaciones de las respuestas deben sumar exactamente 10 puntos.");
            }
        }

}
