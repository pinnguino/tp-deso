# AGENTS.md

Guía para el agente: de dónde sacar la información de análisis y diseño de este proyecto.

## Contexto del proyecto

Sistema de evaluación de candidatos para la consultora de RR. HH. "Capit@l Humano". Trabajo Práctico 2026 de Diseño de Sistemas de Información (UTN FRSF, Ingeniería en Sistemas de Información).

El sistema gestiona puestos, competencias, factores, preguntas y opciones de respuesta; evalúa candidatos mediante cuestionarios y emite reportes (comparativo y orden de mérito).

## Regla principal

Toda la información funcional del sistema está en la carpeta `docs/`. Antes de diseñar, implementar o responder sobre el comportamiento del sistema:

1. Identificá qué tipo de información necesitás con la tabla "Dónde buscar cada cosa".
2. Leé el archivo indicado. No lo reconstruyas de memoria.
3. Si algo no figura en los documentos, decilo explícitamente. **No inventes** pasos, campos, mensajes, reglas ni relaciones.

## Estructura de `docs/`

```text
docs/
├── casos-de-uso/                      <- 5 diagramas de casos de uso (PlantUML, uno por paquete)
│   ├── uc_Autenticacion.puml
│   ├── uc_Candidatos.puml
│   ├── uc_Datos_Basicos.puml
│   ├── uc_Evaluaciones.puml
│   └── uc_Salidas.puml
├── diagrama-clases.puml               <- diagrama de clases (PlantUML)
├── enunciado-deso.md
├── enunciado-diseno.md                <- enunciado del TP de Diseño de Sistemas
└── especificaciones-cu/               <- 29 especificaciones, un .md por caso de uso
    └── CUxxx_Nombre.md
```

## Dónde buscar cada cosa

| Necesito saber... | Fuente |
| :--- | :--- |
| Qué hace un caso de uso: flujo principal, flujos alternativos, mensajes, pre y postcondiciones, requerimientos especiales, observaciones | `docs/especificaciones-cu/CUxxx_*.md` |
| Qué actores existen y con qué casos de uso interactúan | `docs/casos-de-uso/*.puml` |
| Cómo se relacionan los casos de uso entre sí (`«extend»` / `«include»`) | `docs/casos-de-uso/*.puml` |
| Clases del diseño y sus relaciones | `docs/diagrama-clases.puml` |
| Descripción general del problema, objetivo, alcance y reglas de negocio generales | `docs/enunciado-diseno.md` (secciones "Descripción del Problema", "Objetivo" y "Alcances") |
| Pautas, cronograma y entregas del TP | `docs/enunciado-diseno.md` (secciones "Pautas para el desarrollo del TP", "Cronograma" y "Consideraciones finales") |
| Cualquier duda o contradicción entre los archivos derivados | `docs/enunciado-diseno.md` (ver "Orden de prioridad") |

### Sobre `enunciado-deso.md`

Es otro enunciado dentro de `docs/` y no forma parte de la documentación de casos de uso descrita acá. Consultalo solo si el usuario lo pide o si la tarea lo menciona, y no lo mezcles con las especificaciones de `especificaciones-cu/`.

### Orden de prioridad ante contradicciones

1. `docs/enunciado-diseno.md` (fuente original).
2. `docs/especificaciones-cu/` para el comportamiento de cada caso de uso.
3. `docs/casos-de-uso/` para actores y relaciones entre casos de uso.

El diagrama de clases (`docs/diagrama-clases.puml`) es un producto de diseño: úsalo para la estructura de clases, no para decidir el comportamiento funcional, que sale de las especificaciones.

Si detectás una contradicción, informala al usuario indicando los archivos y la sección. No elijas una versión en silencio.

## Convenciones de nombres

- En los diagramas, los casos de uso se llaman `CDUxxx`. En las especificaciones se llaman `CUxxx`. El número es el mismo (`CDU021` = `CU021`).
- Los archivos de especificaciones siguen el patrón `CUxxx_Nombre.md`. Cada uno contiene: Nro, Versión, Actores, Objetivo, Precondiciones, Postcondiciones, Flujos, Asociaciones de Inclusión y de Extensión, Requerimientos Especiales y Observaciones.
- En las tablas de flujos, la columna izquierda es el **Flujo Principal** y la derecha el **Flujo Alternativo**. Los pasos alternativos se numeran con el paso del flujo principal al que pertenecen (por ejemplo, `3.A.1`).

## Índice de diagramas de casos de uso

Todos los archivos están en `docs/casos-de-uso/`.

| Archivo | Paquete en el enunciado original | Actores | Casos de uso |
| :--- | :--- | :--- | :--- |
| `uc_Autenticacion.puml` | uc Autenticación (p. 7) | UsuarioNoAutenticado | CDU001 |
| `uc_Candidatos.puml` | uc Candidatos (p. 7) | Consultor | CDU002 a CDU006, CDU025 |
| `uc_Datos_Basicos.puml` | uc Datos Básicos (p. 8) | Consultor | CDU012 a CDU024, CDU033 |
| `uc_Evaluaciones.puml` | uc Evaluaciones (p. 9) | Consultor, Candidato | CDU008 a CDU011, CDU026 |
| `uc_Salidas.puml` | uc Salidas (p. 9) | Consultor | CDU007, CDU027, CDU028 |

## Índice de especificaciones

Todos los archivos están en `docs/especificaciones-cu/`.

| CU | Nombre | Actor | Archivo |
| :--- | :--- | :--- | :--- |
| 001 | Autenticar usuario | Usuario No Autenticado | `CU001_Autenticar_usuario.md` |
| 006 | Importar Candidatos | Consultor | `CU006_Importar_Candidatos.md` |
| 007 | Exportar Resultados | Consultor | `CU007_Exportar_Resultados.md` |
| 008 | Gestionar Puestos o funciones | Consultor | `CU008_Gestionar_Puestos_o_funciones.md` |
| 009 | Dar de alta Puesto o función | Consultor | `CU009_Dar_de_alta_Puesto_o_funcion.md` |
| 010 | Modificar Puesto o función | Consultor | `CU010_Modificar_Puesto_o_funcion.md` |
| 011 | Dar de baja un Puesto o función | Consultor | `CU011_Dar_de_baja_un_Puesto_o_funcion.md` |
| 012 | Gestión de Competencias | Consultor | `CU012_Gestion_de_Competencias.md` |
| 013 | Dar de alta Competencia | Consultor | `CU013_Dar_de_alta_Competencia.md` |
| 014 | Modificar Competencia | Consultor | `CU014_Modificar_Competencia.md` |
| 015 | Dar de baja Competencia | Consultor | `CU015_Dar_de_baja_Competencia.md` |
| 016 | Gestión de Factores | Consultor | `CU016_Gestion_de_Factores.md` |
| 017 | Dar de alta Factor | Consultor | `CU017_Dar_de_alta_Factor.md` |
| 018 | Modificar Factor | Consultor | `CU018_Modificar_Factor.md` |
| 019 | Dar de baja Factor | Consultor | `CU019_Dar_de_baja_Factor.md` |
| 020 | Gestionar Preguntas | Consultor | `CU020_Gestionar_Preguntas.md` |
| 021 | Dar alta Pregunta | Consultor | `CU021_Dar_alta_Pregunta.md` |
| 022 | Modificar Pregunta | Consultor | `CU022_Modificar_Pregunta.md` |
| 023 | Dar de baja una Pregunta | Consultor | `CU023_Dar_de_baja_una_Pregunta.md` |
| 024 | Gestionar Opciones de Respuestas | Consultor | `CU024_Gestionar_Opciones_de_Respuestas.md` |
| 025 | Evaluar a Candidato | Consultor | `CU025_Evaluar_a_Candidato.md` |
| 026 | Completar Cuestionario | Candidato | `CU026_Completar_Cuestionario.md` |
| 027 | Emitir Reporte Comparativo | Consultor | `CU027_Emitir_Reporte_Comparativo.md` |
| 028 | Emitir Orden de mérito | Consultor | `CU028_Emitir_Orden_de_merito.md` |
| 029 | Dar de alta Opción de Respuesta | Consultor | `CU029_Dar_de_alta_Opcion_de_Respuesta.md` |
| 030 | Modificar Opción de Respuesta | Consultor | `CU030_Modificar_Opcion_de_Respuesta.md` |
| 031 | Dar de baja una opción de Respuesta | Consultor | `CU031_Dar_de_baja_una_opcion_de_Respuesta.md` |
| 032 | Finalizar cuestionarios | Sistema | `CU032_Finalizar_cuestionarios.md` |
| 033 | Generar pregunta con Inteligencia Artificial | Consultor | `CU033_Generar_pregunta_con_Inteligencia_Artificial.md` |

## Cobertura: qué existe y qué no

- **CU002 a CU005 (gestión de Candidatos):** aparecen en el diagrama `docs/casos-de-uso/uc_Candidatos.puml`, pero **no tienen especificación**. El enunciado indica que no forman parte del trabajo práctico. No los especifiques ni los implementes.
- **CU029 a CU031 (alta, modificación y baja de Opción de Respuesta):** tienen especificación, pero **no aparecen en ningún diagrama de casos de uso**. Su relación con CU024 se describe en la sección "Asociaciones de Extensión" de `CU024_*.md`.
- **CU032 (Finalizar cuestionarios):** tiene especificación y su actor es el Sistema, pero **no aparece en ningún diagrama de casos de uso**.

## Inconsistencias conocidas en la documentación

Estas diferencias vienen del enunciado original. No las "corrijas" por tu cuenta: señalalas al usuario si afectan lo que estás haciendo.

1. **Gestionar y Modificar:** en los diagramas, el caso de uso "Modificar" es un `«include»` del caso "Gestionar" (CDU008/010, 012/014, 016/018, 020/022). En las especificaciones, el "Modificar" figura en "Asociaciones de Extensión", con la condición "El actor presiona el botón Modificar".
2. **Nombres "Eliminar" y "Dar de baja":** en el diagrama figura "Dar de baja" (CDU015, CDU019), pero los flujos de CU012 y CU016 invocan "CU015 - Eliminar Competencia" y "CU019 - Eliminar Factor".
3. **CU033:** el paso 3 envía al servicio de IA "competencia, factor, descripción y opciones de respuesta", pero la pantalla del paso 1 solo pide Competencia y Factor. Descripción y Opción de Respuesta aparecen recién en el paso 4, como datos que se cargan automáticamente.
4. **CU025, flujo alternativo 5.A:** dice "El **sistema** selecciona uno o más candidatos… y presiona el botón Quitar". Por contexto probablemente quiso decir "el actor".
5. **CU026, flujos 1.B y 1.C:** en el enunciado original están numerados como `1.A.x`. En la especificación se renumeraron a `1.B.x` y `1.C.x` y se dejó la numeración original anotada entre paréntesis.
6. **Campos vacíos:** donde el enunciado original deja un campo en blanco (Observaciones, Asociaciones, etc.), la especificación lo completa con "No posee". En CU032, las Precondiciones se marcan como "Ninguna *(en blanco en documento)*".

## Reglas de trabajo

- Citá siempre el caso de uso (por ejemplo, "CU021, paso 2.C") cuando justifiques una decisión de diseño o de código.
- Respetá los textos de mensajes, nombres de botones y nombres de campos tal como figuran en las especificaciones.
- Si un requerimiento especial (por ejemplo, el formato del nombre de un archivo exportado o la longitud de una clave) está en la especificación, usalo tal cual. No lo reemplaces por un valor por defecto.
- Si un pedido toca un caso de uso fuera de cobertura (ver sección anterior), avisá antes de avanzar.
