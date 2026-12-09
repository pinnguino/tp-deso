## Pendiente de unificación con el resto del equipo

- `CandidatosDAO`, `CompetenciaDAO` y `AuditoriaDAO` son **stubs** con datos de ejemplo hardcodeados; reemplazarlos por los DAO reales de Karen/Fati.
- Los DTO propios del flujo (`CandidatoEvaluacionDTO`, `ClaveCandidatoDTO`, `PreguntaCuestionarioDTO`, `ItemRespuestaCuestionarioDTO`) reemplazan a los DTO compartidos del diagrama; mapearlos cuando Karen/Fati los creen.
- CU011: `darBajaPuesto` recibe el usuario por parámetro y el stub de auditoría solo escribe en el log; conectar con la auditoría real.
- CU026: confirmar los valores de `app.cuestionario.*`; no figuran en la documentación.
- CU026, observación (3): el total del factor se calcula en memoria porque `Factor` no tiene el campo donde guardarlo.

A mí me toca:
DAOs:
    - PuestoDAO
    - EvaluacionDAO
    - CuestionarioDAO

Gestores:
    - GestorPuestos
    - GestorCuestionarios
    - GestorEvaluacion

Fati
DAOs:
    - FactorDAO
    - PreguntasDAO
    - OpcionDeRespuestaDAO
    - CompetenciaDAO

Gestores:
    - GestorPreguntas
    - GestorFactores

Karen
DAOs:
    - UsuarioDAO
    - AuditoriaDAO
    - CandidatosDAO

Gestores:
    - GestorCandidatos
    - GestorAuditoría
    - GestorCompetencias
    - GestorAutenticacion


