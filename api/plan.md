# PLAN DE INTEGRACIÓN: capas de servicio y DAO (versión final)

Estado: **todas las decisiones cerradas; pendiente de aprobación para ejecutar**. No se modificó `main` ni ninguna rama.

## 0. Instrucciones para el agente que ejecute esto
- Respondé en español. Idioma de commits y PR: español.
- NO modifiques `main`, ni borres ramas, ni hagas `push`, `reset --hard` o `push --force` sin confirmación explícita del usuario.
- Ante cualquier inconsistencia que las fuentes de verdad no resuelvan, detenete y preguntá. No inventes la solución.
- Repo: `/home/pingui/utn/tp` (Spring Boot 4.2.0, Java 25, Maven wrapper `./mvnw`, H2 en memoria, Lombok, POI). Paquete base: `com.utn.deso.tp`.

## 1. Contexto del proyecto
Sistema de evaluación de candidatos para la consultora "Capit@l Humano" (TP 2026, Diseño de Sistemas de Información, UTN FRSF). Gestiona puestos, competencias, factores, preguntas y opciones de respuesta. Evalúa candidatos con cuestionarios y emite reportes (comparativo y orden de mérito).

### Fuentes de verdad (orden de prioridad, definido por el usuario)
1. `docs/diagrama-clases.puml`
2. `docs/especificaciones-cu/` (un `.md` por caso de uso, `CUxxx_*.md`)
3. `docs/enunciado-deso.md`
4. `docs/enunciado-diseno.md` (última fuente)

Si el código contradice una fuente, gana la fuente. Si dos fuentes se contradicen, consultá al usuario. `AGENTS.md` dice que `enunciado-diseno.md` tiene la máxima prioridad, pero para esta tarea el usuario fijó el orden de arriba.

Reglas de `AGENTS.md` que aplican:
- Citá el CU (por ejemplo, "CU021, paso 2.C") al justificar decisiones.
- Respetá los textos de mensajes, nombres de botones y campos de las especificaciones.
- CU002 a CU005 no se especifican ni se implementan.

### Reparto del equipo (según `TODOs.md`)
- **Santi:** `PuestoDAO`, `EvaluacionDAO`, `CuestionarioDAO`, `GestorPuestos`, `GestorCuestionarios`, `GestorEvaluacion`.
- **Fati:** `FactorDAO`, `PreguntasDAO`, `OpcionDeRespuestaDAO`, `CompetenciaDAO`, `GestorPreguntas`, `GestorFactores`.
- **Karen:** `UsuarioDAO`, `AuditoriaDAO`, `CandidatosDAO`, `GestorCandidatos`, `GestorAuditoria`, `GestorCompetencias`, `GestorAutenticacion`.

## 2. Decisiones del usuario (todas cerradas)
1. Los gestores van en el paquete `servicios/`; se mueven los de Karen desde `gestor/`.
2. De Karen se integra `origin/karen` (la `karen` local está atrasada y sin commits propios).
3. Los DAOs de Santi se mantienen como Spring Data JPA.
4. `buscarPorId` y similares devuelven la entidad (o `null`), como el diagrama. **El gestor lanza la excepción** (`ReglaNegocioException`) cuando corresponde. Los DAOs de Karen y Fati no cambian.
5. La carpeta `tmp-integracion/` se conserva hasta cerrar la integración (está en `.git/info/exclude`).
6. Inc. 8 (DTOs): si un DTO propio de Santi no está en el diagrama, se analiza si es necesario. Se conserva solo si hace falta para implementar un CU del `enunciado-deso.md` y no existe uno equivalente en el diagrama; si no, se reemplaza. Se presenta la lista al usuario antes de borrar nada.
7. Inc. 12 (auditoría): se audita solo en las bajas, según las especificaciones (ver tabla en la sección 5, inc. 12).
8. Inc. 14: los parámetros `app.cuestionario.*` quedan configurables con los valores por defecto de Santi (3, 60, 120, 5). Se documenta en el PR que no figuran en la documentación (CU026 y `enunciado-deso.md` no dan números). **Confirmado por el usuario.**
9. Autenticación local (desviación de CU001, paso 5): el usuario y la contraseña se validan contra la base de datos, con hash BCrypt (`spring-security-crypto`), mediante `ServicioAutenticacionBD`, que implementa `ServicioAutenticacionLDAP`. La especificación dice "LDAP de la organización" y no hay LDAP en este proyecto. Se documenta en el PR como desviación. **Confirmado por el usuario.**
10. Vigencia de la sesión: 8 horas, configurable con `app.sesion.duracion-horas=8`. No figura en la documentación; es un valor definido por el equipo. Se documenta en el PR. **Confirmado por el usuario.**
11. CU024 (Gestionar Opciones de Respuestas): la especificación pide listar las opciones cuyo nombre contiene el criterio (pasos 3 y 4, y el requerimiento especial "contiene"), pero el diagrama de clases no declara un método de búsqueda en `GestorPreguntas`. Se implementan solo las extensiones CU029, CU030 y CU031 y la falta de la búsqueda se documenta en el PR como desviación, sin agregar métodos fuera del diagrama. **Confirmado por el usuario (opción B).**
12. El diagrama de clases no coincide con `GestorEvaluacion`: `validarCuestionariosActivos` recibe `List<CandidatoAEvaluarDTO>` (el diagrama dice `List<CandidatoDTO>`), `emitirReporteComparativo` recibe `String nroCandidato` (el diagrama dice `Long idCandidato`) y `exportarAExcel` recibe además `Long idPuesto` (el diagrama no lo tiene). El usuario actualiza el `.puml` para que refleje el código (opción A). `generarPreguntaConIA` se deja en el diagrama y se documenta en el PR como método no implementado, porque CU033 es opcional. **Confirmado por el usuario.**
13. Capa de API REST (paquete `api/`): el proyecto no tenía controladores en ninguna rama. Se agregan endpoints para CU001, CU006, CU008, CU009, CU012, CU013, CU017, CU020, CU021, CU022, CU023, CU025, CU026, CU028 y CU029, más un `@RestControllerAdvice` (400 para `ValidacionException`, 409 para `ReglaNegocioException`) y un interceptor que valida la sesión en memoria con `GestorAutenticacion.validarSesion`. Quedan sin token `/api/auth/**` y `/api/cuestionarios/**` (el candidato se identifica con su clave). El diagrama de clases no modela la capa web, así que no se toca. **Confirmado por el usuario.**

## 3. Estado de las ramas (escaneo del 2026-12-10)
`main` está en f8ab82c ("Agregar dependencias en pom.xml"). Las tres ramas parten de `main`.

| Rama | Commits | Capa DAO | Capa servicio | Tests |
|---|---|---|---|---|
| `santi` | 10 (HEAD cc7517d) | `PuestoDAO`, `EvaluacionDAO`, `CuestionarioDAO` (Spring Data). Stubs `@Component` de `CandidatosDAO`, `CompetenciaDAO`, `AuditoriaDAO`. | `GestorPuestos`, `GestorCuestionarios`, `GestorEvaluacion` en `servicios/`. DTOs propios, excepciones, `ConfiguracionCuestionario`. Entidades con JPA. | Compila y pasan. 3 tests de gestores y `TpApplicationTests`. |
| `gestionpreguntasycompetencias` | 1 (HEAD 05f66ba) | Interfaces `CompetenciaDAO`, `FactorDAO`, `PreguntasDAO`, `OpcionDeRespuestaDAO` con `*DAOImpl` en `dao/impl/`. | `GestorPreguntas`, `GestorFactores` en `servicios/`. 4 DTOs. | Compila y pasa. Solo `TpApplicationTests`. |
| `origin/karen` | 9 (HEAD 0025614) | Interfaces `UsuarioDAO`, `AuditoriaDAO`, `CandidatosDAO` con `*DAOImpl`. | `GestorAuditoria`, `GestorAutenticacion`, `GestorCandidatos`, `GestorCompetencias` en `gestor/`. `ServicioAutenticacionLDAP`. `CandidatoDTO`, `CompetenciaDTO`. | **No compila**: `GestorCompetencias` usa `CompetenciaDAO`, que no existe en su rama. Sin tests propios. |

### Conflictos de merge previsibles (`git merge-tree`)
- `main` con cada rama: ninguno.
- `santi` con `gestionpreguntasycompetencias`: `dao/CompetenciaDAO.java` (agregar/agregar), `entidad/preguntas/ItemsRespuesta.java`, `OpcionDeRespuesta.java`, `Pregunta.java`.
- `santi` con `origin/karen`: `dao/AuditoriaDAO.java` y `dao/CandidatosDAO.java` (agregar/agregar).
- `gestionpreguntasycompetencias` con `origin/karen`: ninguno de texto. Karen depende de `CompetenciaDAO` de Fati.

## 4. Firmas de DAO según el diagrama (referencia)
- `UsuarioDAO`: `buscarPorNombre(String): Usuario`.
- `AuditoriaDAO`: `guardar(RegistroAuditoria): void`.
- `CandidatosDAO`: `guardar`, `actualizar`, `eliminar(String)`, `buscarPorId(String): Candidato`, `buscarCandidatos(apellido, nombre, nroCandidato): List<Candidato>`.
- `PuestoDAO`: `guardar`, `actualizar`, `eliminar(Long)`, `buscarPorId(Long): Puesto`, `buscarPorCriterio(codigo, nombre, empresa): List<Puesto>`, `listarTodos()`.
- `CompetenciaDAO`: `guardar`, `actualizar`, `eliminar(Long)`, `buscarPorId(Long)`, `buscarPorCriterio(nombre)`, `estaEnUso(Long): Boolean`.
- `FactorDAO`: `guardar`, `actualizar`, `eliminar(Long)`, `buscarPorId(Long)`, `buscarPorCriterio(nombreCompetencia, nombreFactor)`.
- `PreguntasDAO`: `guardar`, `actualizar`, `eliminar(Long)`, `buscarPorId(Long)`, `existePregunta(nombre, enunciado, idFactor): Boolean`, `buscarPorCriterio(competencia, factor, nombre)`.
- `OpcionDeRespuestaDAO`: `guardar`, `actualizar`, `eliminar(Long)`, `buscarPorId(Long)`, `buscarPorCriterio(nombre)`, `estaEnUso(Long): Boolean`.
- `EvaluacionDAO`: `guardar(Evaluacion): Evaluacion`, `actualizar`, `eliminar(Long)`, `buscarPorId(Long)`, `buscarPorPuesto(Long): List<Evaluacion>`.
- `CuestionarioDAO`: `guardar(Cuestionario): Cuestionario`, `actualizar`, `eliminar(Long)`, `buscarPorId(Long)`, `buscarActivoPorCandidato(String): Cuestionario`, `buscarCuestionariosActivos(String): List<Cuestionario>`, `buscarCuestionariosVencidos(): List<Cuestionario>`.

## 5. Inconsistencias y resolución
| # | Inconsistencia | Archivos | Fuente | Resolución | Riesgo |
|---|---|---|---|---|---|
| 1 | DAOs como interfaz (Karen, Fati) vs clases `@Component` stub (Santi) con el mismo nombre. | `AuditoriaDAO`, `CandidatosDAO`, `CompetenciaDAO` | Diagrama: `interface`. | Quedan las interfaces e implementaciones reales. Se borran los stubs de Santi. | Alto |
| 2 | Los stubs devuelven `Optional<X>` y los gestores usan `.orElseThrow(...)`. El diagrama devuelve `X`. | `GestorPuestos:193`, `GestorEvaluacion:125` | Diagrama | Gestores: chequeo de `null` y `ReglaNegocioException` (decisión 4). Reescribir mocks de los tests. | Medio |
| 3 | Los stubs crean datos de ejemplo al consultar. | stubs | Especificaciones | Se eliminan. Los tests no deben depender de eso. | Medio |
| 4 | Entidades: Santi las hizo JPA con `Long id`. Fati cambió a `Long` sin anotaciones JPA, y `OpcionDeRespuesta.id` sigue `Integer`. Los `DAOImpl` de Fati usan `EntityManager`. | `Pregunta`, `ItemsRespuesta`, `OpcionDeRespuesta` | Diagrama: ids `Long` | Resolver a favor de la versión JPA de Santi. Verificar que `GestorPreguntas` y `GestorFactores` compilen. | Alto |
| 5 | Constructor de `ItemsRespuesta`: Santi arregla el bug (asigna `descripcion`). Fati lo reemplaza por `@AllArgsConstructor`. | `ItemsRespuesta` | — | Mantener el constructor explícito de Santi. Buscar usos del de 6 argumentos. | Bajo |
| 6 | Dos paquetes de gestores (`servicios/` y `gestor/`). | gestores de Karen | Decisión 1 | Mover los de Karen a `servicios/` y actualizar imports. | Medio |
| 7 | `GestorPuestos` usa `AuditoriaDAO` directo. El diagrama define `GestorAuditoria`. | `GestorPuestos` | Diagrama | Usar `GestorAuditoria.registrarOperacion(...)`. Ajustar tests. | Medio |
| 8 | DTOs propios de Santi (`CandidatoEvaluacionDTO`, `ClaveCandidatoDTO`, `PreguntaCuestionarioDTO`, `ItemRespuestaCuestionarioDTO`, y los demás de `dto/`) frente al diagrama. | `dto/` | Diagrama y `enunciado-deso.md` | Criterio de la decisión 6. Lista al usuario antes de borrar. | Medio |
| 9 | `PuestoDAO`, `CuestionarioDAO`, `EvaluacionDAO` usan `Optional`, `findBy...` y `listarTodos`. Las firmas difieren del diagrama. | DAOs de Santi | Diagrama | Spring Data (decisión 3). Cubrir cada firma de la sección 4 con métodos `default` que devuelvan la entidad o `null` (decisión 4). | Medio |
| 10 | `CompetenciaDAO` de Fati agrega `buscarPorCodigo`, que el diagrama no tiene. | `CompetenciaDAO` | Diagrama | Se mantiene, porque lo usa `GestorCompetencias`. Avisar a Fati. | Bajo |
| 11 | `modificarPregunta` es package-private. | `GestorPreguntas` | Diagrama | Hacerlo `public`. | Bajo |
| 12 | Auditoría comentada en `GestorPreguntas` y ausente en `GestorFactores`. | gestores de Fati | CU011, CU015, CU019, CU023, CU031 | Auditar solo las bajas (tabla abajo). | Medio |
| 13 | `pom.xml`: Santi agrega POI 5.2.5 y `mockito-junit-jupiter`. | `pom.xml` | — | Sin conflicto. Se mantiene el de Santi. | Bajo |
| 14 | Los valores `app.cuestionario.*` no figuran en la documentación. | `application.properties` | CU026 | Cerrado: se mantienen 3, 60, 120, 5 como configuración por defecto (decisión 8). Documentar en el PR. | Bajo |
| 15 | Fati y Karen no tienen tests. Los de Santi mockean los stubs. | `src/test` | — | Reescribir tests de Santi y agregar tests de integración. | Medio |

### Inc. 12: auditoría solo en bajas
| CU | Operación | Dónde se implementa |
|---|---|---|
| CU011 | Baja de Puesto | `GestorPuestos` (ya lo hace con el stub) |
| CU015 | Baja de Competencia | `GestorCompetencias` (Karen, ya lo hace) |
| CU019 | Baja de Factor, **más un registro por cada pregunta eliminada en cascada** | `GestorFactores` (hoy no audita) |
| CU023 | Baja de Pregunta | `GestorPreguntas` (llamada comentada) |
| CU031 | Baja de Opción de Respuesta | `GestorPreguntas` (hoy no audita) |

Alta y modificación no auditan. Cada registro lleva usuario, fecha y hora. Verificar que `GestorFactores` elimine lógicamente las preguntas del factor (CU019).

## 6. Plan de ejecución
Orden de merge: Fati, luego Karen, luego Santi. Así Karen compila con `CompetenciaDAO`, y Santi queda al final porque tiene todos los conflictos.

1. [git] — Verificar — Que el working tree esté limpio (`git status --short`, ignorando `.opencode/`, `AGENTS.md`, `docs/`, `tmp-integracion/`, `plan.md`) y que se esté en `main`. Si no, detenerse y preguntar.
2. [git] — Crear — La rama `integracion/servicio-dao` desde `main` y moverse a ella.
3. [git] — Fusionar — `gestionpreguntasycompetencias` con `git merge --no-ff gestionpreguntasycompetencias`. Esperado: sin conflictos.
4. [./mvnw] — Ejecutar — `./mvnw -q test`. Esperado: compila y pasa.
5. [git] — Fusionar — `origin/karen` con `git merge --no-ff origin/karen`. Esperado: sin conflictos de texto.
6. [src/main/java/com/utn/deso/tp/gestor/*] — Mover — Los gestores de Karen a `src/main/java/com/utn/deso/tp/servicios/`, con `git mv`. Cambiar el `package` y actualizar los imports (inc. 6). Commit propio.
7. [./mvnw] — Ejecutar — `./mvnw -q test`. Esperado: compila y pasa.
8. [git] — Fusionar — `santi` con `git merge --no-ff santi`. Esperados 6 conflictos: `dao/CompetenciaDAO.java`, `dao/AuditoriaDAO.java`, `dao/CandidatosDAO.java`, `ItemsRespuesta.java`, `OpcionDeRespuesta.java`, `Pregunta.java`.
9. [dao/CompetenciaDAO.java, dao/AuditoriaDAO.java, dao/CandidatosDAO.java] — Resolver — Quedarse con las interfaces de Karen y Fati; descartar los stubs de Santi (incs. 1 y 3).
10. [entidad/preguntas/{ItemsRespuesta,OpcionDeRespuesta,Pregunta}.java] — Resolver — Quedarse con la versión JPA de Santi (`Long id`, anotaciones, relaciones). Conservar el constructor explícito de `ItemsRespuesta` (incs. 4 y 5). Verificar que ningún código de Fati use constructores que ya no existan.
11. [servicios/GestorPuestos.java, GestorEvaluacion.java, GestorCuestionarios.java] — Adaptar — Reemplazar `Optional.orElseThrow` por chequeo de `null` con `ReglaNegocioException` (inc. 2). En `GestorPuestos`, reemplazar `AuditoriaDAO` por `GestorAuditoria` (inc. 7). Respetar los mensajes de las especificaciones.
12. [dao/PuestoDAO.java, EvaluacionDAO.java, CuestionarioDAO.java] — Adaptar — Agregar métodos `default` que cubran cada firma de la sección 4 y devuelvan la entidad o `null` (inc. 9). Mantener Spring Data.
13. [servicios/GestorPreguntas.java, GestorFactores.java] — Corregir — `modificarPregunta` público (inc. 11). Conectar `GestorAuditoria` solo en las bajas de pregunta (CU023), opción de respuesta (CU031) y factor (CU019, con un registro por cada pregunta eliminada en cascada). Verificar que la baja de factor elimine lógicamente sus preguntas (inc. 12).
14. [src/test/java/.../servicios/*Test.java] — Reescribir — Los mocks de los tests de Santi para los DAOs reales y `GestorAuditoria`. Agregar tests de `GestorPreguntas`, `GestorFactores`, `GestorCompetencias`, `GestorCandidatos` (inc. 15).
15. [dto/] — Revisar — Aplicar el criterio de la decisión 6 a cada DTO propio de Santi. Presentar al usuario la lista (conservar o reemplazar, con el CU que lo justifica) antes de borrar (inc. 8).
16. [src/main/resources/application.properties] — Mantener — Los cuatro parámetros `app.cuestionario.*` tal como están (inc. 14).
17. [./mvnw] — Ejecutar — `./mvnw -q test` tras resolver los conflictos y antes del commit del merge. Esperado: todo en verde.
18. [src/test/java/.../integracion/] — Agregar — Tests de integración con H2 que cubran:
    - Contexto Spring con todos los DAO.
    - Competencia → Factor → Pregunta → ItemsRespuesta (persistir y leer).
    - Puesto con competencias reales.
    - Evaluación de un candidato con `CandidatosDAO` real.
    - Auditoría de CU011.
19. [git] — Commitear — El merge y las correcciones. Mensajes en español, un commit por cambio lógico.
20. [./mvnw] — Ejecutar — `./mvnw test` completo. **Criterio de salida:** solo si todo pasa se habilita abrir el PR.
21. [PR hacia main] — Redactar — No hacer `push` ni abrir el PR sin confirmación del usuario.
    - **Título:** `Integración de capas de servicio y DAO (Puestos, Cuestionarios, Evaluación, Candidatos, Competencias, Preguntas)`
    - **Descripción:** ramas incorporadas y orden; tabla de inconsistencias resueltas (sección 5); stubs reemplazados; cambios de firma respecto del diagrama; valores `app.cuestionario.*` sin respaldo documental (3, 60, 120, 5); resultado de tests; pendientes para el equipo (aviso a Fati por `buscarPorCodigo`).
22. [tmp-integracion/] — Conservar — Queda hasta cerrar la integración. Se borra solo cuando el usuario confirme el cierre.

## 7. Rollback
- **Merge con conflictos que no se resuelven:** `git merge --abort`.
- **Merge ya commiteado y con tests que fallan:** volver al commit anterior de `integracion/servicio-dao` con `git reset --hard <hash>` solo con confirmación explícita, o descartar la rama y recrearla desde `main`.
- **`main` y las ramas originales** no se tocan hasta el PR, así que siempre se puede volver borrando `integracion/servicio-dao` (con confirmación).

## 8. Pendientes
Ninguno abierto. Falta la aprobación del usuario para empezar el paso 1.
