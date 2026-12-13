# Plan de integración Backend (Spring Boot) ↔ Frontend (Next.js)

Documento de trabajo. Referencias: rama `integration/dao-gestores` (API completa) y prototipo
`capital-humano-frontend` (Next 15 + React 19 + TypeScript). El contrato detallado del backend está en
`api/docs/contrato-api-frontend.md`; este plan lo traduce a tareas concretas sobre las pantallas existentes,
sin cambiar la estética (tokens de `app/globals.css`, tipografías DM Sans/Manrope, paleta navy/verde).

---

## 0. Punto de partida verificado

| Elemento | Estado real |
| :-- | :-- |
| Backend | Rama actual `integration/dao-gestores`. API REST completa en `/api/**`, sesión por token `Bearer`, CORS para `localhost:3000`. Persistencia H2 en memoria, seed del perfil `dev`. |
| Frontend | Prototipo navegable, 100 % datos demo + `localStorage`. No llama a la API. `lib/api-client.ts` existe pero no envía token; `uploadFile` usa el campo `file`. |
| Frontend en el repo | `tp-deso/frontend/` es el scaffold de `create-next-app` (no es el prototipo). Hay que reemplazarlo por el prototipo. |
| Autenticación | Consultor: usuario/contraseña (seed `docente` en `application-dev.properties`). Candidato: tipo de documento + nro de documento + clave; **no** recibe token. |
| Fuera de alcance del backend | CU007 (exportar resultados) y CU033 (IA). CU032 es tarea programada, sin endpoint. |

Contradicciones/observaciones detectadas (se mantienen tal cual la documentación):

1. `GET /api/candidatos` devuelve también candidatos con baja lógica y `CandidatoDTO` no expone
   `eliminado` ni `escolaridad` (la entidad sí los tiene).
2. El portal del prototipo pide “Número de candidato”, pero CU001 paso 3.A.1 exige tipo y número de
   documento. El backend implementa la especificación.
3. No existe endpoint que devuelva las filas de candidatos de una evaluación (estado, accesos, resultado).
   Esa información sólo está en `POST /api/evaluaciones/orden-merito`.
4. `EvaluacionResumenDTO` no incluye `idPuesto` (se filtra por query) ni nombre del puesto.
5. El prototipo no tiene pantalla para CU027 (reporte comparativo), pero el backend lo expone.
6. CU033 sólo existe como demo local en el prototipo.

### 0.1 Estado de ejecución (cierre)

Todas las fases F0–F7 se ejecutaron y verificaron contra el backend en el perfil `dev`.

| Fase | Estado | Verificación |
| :-- | :-- | :-- |
| F0 | Cerrada | Prototipo copiado a `frontend/`, dependencias instaladas, `.env.example` y scripts `typecheck`/`lint`. |
| F1 | Cerrada | `lib/api/client.ts`, `dto.ts`, `adapters.ts`, `endpoints.ts`; sesión del consultor con token Bearer y 401 → login. |
| F2 | Cerrada | Login consultor (`docente`/`capital2026`), recarga con `GET /auth/sesion`, logout y métricas del overview desde la API. |
| F3 | Cerrada | Importación CSV real (2 creados, 1 actualizado, 0 eliminados) y mensajes de fila inválida del backend. |
| F4 | Cerrada | Altas y modificaciones de puestos, competencias, factores, preguntas y opciones; duplicados y ponderaciones ≠ 10 muestran el mensaje del backend. |
| F5 | Cerrada | CU025 completo: validación de cuestionarios activos, competencias no evaluables, claves de 8 caracteres, alta de evaluación y Excel. |
| F6 | Cerrada | Portal CU026 de punta a punta hasta COMPLETO; orden de mérito con los tres grupos y reporte comparativo. |
| F7 | Cerrada | `npm run lint`, `npm run build`, `mvnw test` (129 pruebas) y E2E manual en navegador. |

Ajustes mínimos de backend aplicados (sin cambios de contrato):

1. `CandidatosDAOImpl.buscarCandidatos` filtra `c.eliminado = false` (CU025, paso 1; CU006).
2. `PreguntasDAO.existePregunta` admite el id a excluir y `GestorPreguntas.modificarPregunta` lo usa: sin
   este ajuste, CU022 rechazaba cualquier modificación porque la propia pregunta contaba como duplicada
   (se mantiene el 409 de CU022, paso 2.C para duplicados reales).

---

## 1. Inventario de endpoints a integrar

Todos requieren `Authorization: Bearer <token>` salvo `/api/auth/**` y `/api/cuestionarios/**`.

| CU | Método y ruta | Request | Response | Pantalla |
| :-- | :-- | :-- | :-- | :-- |
| 001 | `POST /api/auth/login` | `{usuario, contrasenia}` | `{token, usuario, tipoUsuario}` / 401 `{mensaje}` | Login consultor |
| 001 | `GET /api/auth/sesion` | — | `{token, usuario, tipoUsuario}` / 401 | Restaurar sesión al recargar |
| 001 | `POST /api/auth/logout` | — | 204 | Cerrar sesión |
| 001 | `POST /api/auth/candidato` | `{tipoDocumento, nroDocumento, clave}` | `CuestionarioDTO` / 401 `{mensaje}` | Login candidato |
| 006 | `POST /api/candidatos/importar-archivo` | multipart campo `archivo` | `{candidatosCreados, candidatosActualizados, candidatosEliminados}` | Importar candidatos |
| 006 | `GET /api/candidatos?apellido=&nombre=&nroCandidato=` | — | `CandidatoDTO[]` | Importar / Evaluar |
| 008-011 | `GET/POST/PUT/DELETE /api/puestos` (+ `GET /api/puestos/{id}`) | `PuestoDTO` | `PuestoDTO` / 201 / 200 / 409 | Puestos |
| 009 | `GET/POST /api/empresas` | `{razonSocial, cuit}` | `{id, razonSocial, cuit}[]` | Puestos (empresa) |
| 012-015 | `GET/POST/PUT/DELETE /api/competencias` | `CompetenciaDTO` | idem | Competencias |
| 016-019 | `GET/POST/PUT/DELETE /api/factores` | `FactorDTO` | idem | Factores |
| 020-023 | `GET/POST/PUT/DELETE /api/preguntas` | `PreguntaDTO` | idem | Preguntas |
| 024, 029-031 | `GET/POST/PUT/DELETE /api/opciones-respuesta` | `OpcionDeRespuestaDTO` | idem | Opciones de respuesta |
| 025 | `POST /api/evaluaciones/validar-cuestionarios` | `CandidatoAEvaluarDTO[]` | igual + `habilitado` | Evaluar (paso 1) |
| 025 | `GET /api/puestos/{id}/competencias` | — | `PuestoCompetenciaDTO[]` | Evaluar (paso 2) |
| 025 | `GET /api/puestos/{id}/condiciones-factores` | — | `string[]` (competencias no evaluables) | Evaluar (paso 2) |
| 025 | `POST /api/evaluaciones/claves` | `CandidatoAEvaluarDTO[]` | `CandidatoClaveDTO[]` | Evaluar (paso 3) |
| 025 | `POST /api/evaluaciones` | `{idPuesto, claves:[CandidatoClaveDTO]}` | `{idEvaluacion}` / 201 | Evaluar (paso 3/4) |
| 025 | `POST /api/evaluaciones/exportar-claves` | `{idPuesto, claves}` | `.xls` (blob) | Evaluar (paso 4) |
| 026 | `GET /api/cuestionarios/{nroCandidato}/activo` | — | `CuestionarioDTO` | Portal |
| 026 | `POST /api/cuestionarios/{id}/iniciar` | — | `CuestionarioDTO` (primer bloque) | Portal |
| 026 | `PUT /api/cuestionarios/{id}/respuestas` | `{idPregunta: idItemRespuesta}` | `CuestionarioDTO` (siguiente bloque o COMPLETO) | Portal |
| 028 | `GET /api/evaluaciones?idPuesto=` | — | `EvaluacionResumenDTO[]` | Orden de mérito |
| 028 | `POST /api/evaluaciones/orden-merito` | `{idPuesto, idsEvaluaciones}` | `OrdenMeritoDTO` | Orden de mérito |
| 027 | `GET /api/evaluaciones/reporte-comparativo?idPuesto=&nroCandidato=` | — | `ReporteComparativoDTO` | Reporte comparativo (nueva vista) |

Convenciones: búsquedas “contiene” (excepto `nroCandidato`, exacto); datos literales en mayúsculas;
ponderaciones de pregunta suman exactamente 10; fechas `yyyy-MM-dd` / `yyyy-MM-ddTHH:mm:ss`.

---

## 2. Brechas entre el prototipo y el contrato (y resolución)

| # | Brecha | Resolución planificada |
| :-- | :-- | :-- |
| B1 | `api-client` no autentica: usa `credentials: "include"` y nunca envía `Authorization`. | Guardar `token` y `tipoUsuario` en `localStorage` (`capital-humano-session`); agregar `Authorization: Bearer`; ante 401 limpiar y volver al login. |
| B2 | Login consultor valida `CONSULTOR/capital2026` en el navegador. | Llamar `POST /api/auth/login`; mostrar `mensaje` del 401; conservar el texto de ayuda de la demo con las credenciales del seed `dev` (`docente`). |
| B3 | Portal pide número de candidato + clave. | Cambiar el formulario a **Tipo de documento** (select DNI/LE/LC/PP) + **Número de documento** + **Clave**, manteniendo la tarjeta, íconos y estilos (CU001, 3.A.1). |
| B4 | Portal arma bloques por competencia (2 preguntas por factor) en el cliente. | El backend ya entrega un bloque por respuesta (`bloqueActual`, `totalBloques`, `preguntas`). Eliminar `buildQuestionBlocks` y renderizar `cuestionario.preguntas`; barra de progreso = `bloqueActual/totalBloques`; los pasos del wizard se generan para N bloques. |
| B5 | Respuestas del portal se guardan en `localStorage`. | Persistir en servidor con `PUT /respuestas` al presionar “Siguiente/Finalizar”; eliminar `answerStorageKey` y la restauración local (el backend retoma el bloque pendiente). |
| B6 | El portal valida estados/tiempos en el cliente (`MAX_ACCESSES = 3`, cálculo de puntaje). | Dejar que decida el backend: 409 con `mensaje` (accesos, tiempo, no en proceso) y 400 con `errores` (preguntas sin responder). El puntaje lo calcula el backend; el portal sólo informa COMPLETO. |
| B7 | Importación parsea y escribe candidatos en el navegador. | Mantener vista previa local (UX), pero ejecutar la importación real con `uploadFile("/candidatos/importar-archivo", file, "archivo")` y refrescar `GET /api/candidatos`. Mostrar `errores` del 400 y el resumen creados/actualizados/eliminados del backend. |
| B8 | IDs son `string` (`cmp-1`, `pos-1`); backend usa `Long`/`nroCandidato`. | Capa de adaptación `lib/api/*.ts`: `String(dto.id)`. `id` de candidato = `nroCandidato`. No cambiar los componentes. |
| B9 | Factor usan `competencyId`; backend devuelve `nombreCompetencia`. | Resolver `competencyId` buscando la competencia por nombre en el catálogo cargado (los nombres son únicos). |
| B10 | Pregunta usa `competencyId`, `factorId`, `answerOptionId`, `weights[]`. | `factorId = String(idFactor)`; `competencyId` por nombre de competencia; `answerOptionId = String(idOpcionRespuesta)`; `weights` = `respuestas` ordenadas por `orden` → `ponderacion`. |
| B11 | `type` de competencia es `"Técnica" | "Actitudinal"`. | Mapear `TECNICA→Técnica`, `ACTITUDINAL→Actitudinal`. |
| B12 | Puesto usa `company` libre y `competencies[{competencyId, requiredWeight}]`. | Cargar empresas de `GET /api/empresas` en el `datalist`; si la empresa escrita no existe, pedir CUIT en un campo inline del mismo formulario y crear con `POST /api/empresas` antes del alta del puesto; `competencias[].idCompetencia` se obtiene del `id` de competencia. |
| B13 | Evaluar candidatos filtra “activos” con `deleted` local y valida cuestionarios con `evaluations`. | Listar con `GET /api/candidatos` (sin filtro local); validar con `POST /validar-cuestionarios` (`habilitado:false`) y mostrar el mismo bloque de error; validar competencias con `GET /puestos/{id}/condiciones-factores`. |
| B14 | Claves se generan en el navegador (`makeKey`). | Pedirlas a `POST /api/evaluaciones/claves` al entrar al paso 3; enviarlas en `POST /api/evaluaciones`. |
| B15 | Evaluación se guarda en `localStorage` con snapshot del cuestionario. | No guardar nada: crear con el endpoint y mostrar `idEvaluacion`. Quitar `demo-data`/`localStorage` de evaluaciones. |
| B16 | Orden de mérito se calcula en el cliente (aprobados/no aprobados, puntajes). | Consumir `POST /orden-merito` y renderizar `candidatosAprobados`, `candidatosNoAprobados`, `otrosCandidatos` (ya vienen ordenados y con puntaje/estado/fechas/accesos). |
| B17 | Filas de mérito esperan `candidate` y `evaluationId`. | Ajustar `MeritTable` a `CandidatoMeritoDTO` (documento, apellido, nombre, puntaje, estado, fechas, accesos); se pierde “N° candidato” y el id de evaluación porque el DTO no los trae. |
| B18 | App usa `demoCompanies`, `demoCandidates`, etc. globalmente. | Reemplazar por estado cargado desde la API; eliminar `lib/demo-data.ts` al final. |
| B19 | CU027 sin pantalla. | Agregar ítem “Reporte comparativo” en `CONFIGURACIÓN`/`SALIDAS` con el mismo patrón `SectionTitle + panel + table`: elegir puesto y candidato (desde orden de mérito) y mostrar requerido vs. obtenido. |
| B20 | CU033 botón “Generar con IA” promete servicio inexistente. | Mantener la sugerencia local y el aviso actual (el backend no expone CU033). |

---

## 3. Arquitectura de la integración (decidida)

```text
frontend/
├── app/                     (sin cambios de estilo)
├── components/              (mismos componentes visuales; se cambia la fuente de datos)
├── lib/
│   ├── api/client.ts        (token, errores, blob, multipart)
│   ├── api/auth.ts          (login, sesión, logout, login candidato)
│   ├── api/catalogos.ts     (empresas, competencias, factores, preguntas, opciones, puestos)
│   ├── api/candidatos.ts    (listado, importación)
│   ├── api/evaluaciones.ts  (validar, claves, crear, exportar, listar, mérito, comparativo)
│   ├── api/cuestionarios.ts (activo, iniciar, respuestas)
│   ├── api/adapters.ts      (DTO ↔ modelos de `lib/types.ts`)
│   ├── session.ts           (localStorage de token/tipoUsuario)
│   └── types.ts             (se conserva; sólo se agregan tipos de respuesta)
└── .env.local               NEXT_PUBLIC_API_BASE_URL=http://localhost:8080/api
```

Reglas:

- Ningún componente arma URLs ni interpreta DTOs: sólo llama funciones de `lib/api/*` y recibe modelos
  ya adaptados.
- Toda mutación (alta/modificación/baja) termina con una recarga del listado afectado (el backend responde
  201/200 sin cuerpo).
- Los mensajes de error se muestran tal como llegan: `errores[]` unidos y `mensaje` literal (respetar los
  textos de las especificaciones).
- 401 ⇒ limpiar sesión y volver al login.
- Se elimina la persistencia de datos en `localStorage`; sólo se guarda el token.

---

## 4. Fases de trabajo

### F0 — Preparación del workspace

1. Copiar el prototipo `capital-humano-frontend/capital-humano-frontend/*` sobre `tp-deso/frontend/`
   (reemplazando el scaffold), conservando `.gitignore` del repo.
2. Restaurar `package.json`, `tsconfig.json` (`@/*`), `next.config.ts`, `app/`, `components/`, `lib/`.
3. Crear `.env.example` y `.env.local` con `NEXT_PUBLIC_API_BASE_URL=http://localhost:8080/api`.
4. Backend: copiar `application-dev.properties.example` → `application-dev.properties` y definir la
   contraseña del usuario `docente` (CONSULTOR). Levantar con `./mvnw spring-boot:run`.

Criterio de aceptación: `npm run dev` abre el prototipo idéntico al original; `npm run lint` (tsc) sin
errores antes de tocar datos.

### F1 — Cliente API y sesión

1. Reescribir `lib/api-client.ts` → `lib/api/client.ts`:
   - `getToken/setToken/clearSession`, header `Authorization`;
   - lectura de errores `{errores}` y `{mensaje}`;
   - `apiRequest<T>`, `uploadFile(path, file, "archivo")`, `downloadBlob(path, body, fallbackName)`.
2. `lib/api/auth.ts`: `login`, `sesion`, `logout`, `loginCandidato`.
3. `HRWorkspace`: reemplazar el login simulado por `login()` (usuario en mayúsculas, `contrasenia`);
   restaurar sesión con `GET /auth/sesion` al montar; logout con `POST /auth/logout`.
4. Actualizar el texto de ayuda de la demo con las credenciales del seed `dev`.

Aceptación: login correcto e incorrecto (mensaje literal “El usuario o la contraseña no son válidos”),
recarga mantiene sesión, logout vuelve al login.

### F2 — Datos maestros (Puestos, Competencias, Factores, Preguntas, Opciones)

1. Cargar catálogos al entrar al panel: `GET /api/competencias`, `/api/factores`,
   `/api/opciones-respuesta`, `/api/puestos`, `/api/empresas` (en paralelo) y derivar cruzados
   (competencia de factor, ítems de opción, cantidad de factores por competencia).
2. **Competencias**: alta `POST /api/competencias` (tipo `TECNICA`/`ACTITUDINAL`); mostrar errores 400/409;
   contar factores con los datos cargados.
3. **Factores**: alta `POST /api/factores` con `nombreCompetencia` tomado de la competencia elegida;
   validar orden libre en cliente como refuerzo, pero aceptar el 409 del backend.
4. **Opciones**: alta `POST /api/opciones-respuesta` (items consecutivos desde 1, descripciones únicas);
   modificación `PUT` sin cambiar nombre ni cantidad de ítems; baja `DELETE`.
5. **Preguntas**: alta/modificación `POST/PUT /api/preguntas` con `respuestas[].orden/ponderacion` desde
   `weights` (suma 10); baja `DELETE`; búsqueda con `competencia/factor/nombre`.
6. **Puestos**: listado `GET /api/puestos`; edición con `GET /api/puestos/{id}` (trae competencias);
   alta con empresas del catálogo + creación de empresa nueva (CUIT inline); baja y modificación desde la
   grilla (agregar acción “Dar de baja” en el menú de fila, manteniendo el ícono actual).

Aceptación: cada alta/modificación/baja se refleja tras recargar y los 409 muestran el texto del backend.

### F3 — Importar candidatos (CU006)

1. Conservar selección y vista previa local del CSV (encabezados con `;`).
2. Enviar el archivo con `uploadFile("/candidatos/importar-archivo", file, "archivo")`.
3. Usar `candidatosCreados/Actualizados/Eliminados` en la tarjeta “RESUMEN DE IMPORTACIÓN”.
4. Mostrar `errores` del 400 en el bloque `inline-error` existente.
5. Listar candidatos con `GET /api/candidatos` para “Evaluar candidatos”.

Aceptación: CSV válido actualiza la grilla; CSV con fila inválida no importa nada y lista todos los errores.

### F4 — Evaluar candidatos (CU025)

1. Paso 1: buscar con `GET /api/candidatos?apellido=&nombre=&nroCandidato=` (nro exacto); mantener las dos
   grillas y el retiro.
2. “Siguiente”: `POST /evaluaciones/validar-cuestionarios`; si algún `habilitado` es `false`, mostrar el
   bloque de error actual con “Apellido, Nombre · N° …”.
3. Paso 2: `GET /api/puestos` (ya cargado), `GET /puestos/{id}/condiciones-factores`; si devuelve nombres,
   mostrar `alert-error` “Competencias no evaluables” y no avanzar.
4. Paso 3: `POST /evaluaciones/claves` con los candidatos seleccionados; renderizar claves en la tabla
   (mismo formato `<code class="access-key">`).
5. “Finalizar”: `POST /api/evaluaciones` con `{idPuesto, claves}`; guardar `idEvaluacion` para la pantalla
   de éxito.
6. “Exportar claves a Excel”: `POST /evaluaciones/exportar-claves` como blob y descargar con el nombre del
   header; reemplaza el armado HTML actual.
7. Eliminar la escritura en `localStorage` de evaluaciones.

Aceptación: flujo completo contra el seed (`ANALISTA DE RRHH`, `C-1..C-3`); claves de 8 caracteres;
cuestionarios ACTIVO creados; Excel descargado.

### F5 — Portal del candidato (CU026)

1. Login: `POST /auth/candidato` con tipo y nro de documento + clave; errores con el mensaje literal
   “Los datos ingresados no son válidos o no existe un cuestionario para el Candidato”.
2. Instrucciones: mostrar `nombrePuesto`; no prometer cantidad de bloques hasta iniciar (el DTO de
   instrucciones llega con 0). Mantener tarjetas y botones.
3. “Aceptar y comenzar”: `POST /cuestionarios/{id}/iniciar`; renderizar `preguntas` del bloque actual con
   sus `respuestas` (ítems) como radios.
4. “Siguiente/Finalizar”: `PUT /cuestionarios/{id}/respuestas` con `{idPregunta: idItem}`; ante 400 mostrar
   `errores` en el bloque actual; ante 409 mostrar mensaje y pasar a la tarjeta bloqueada.
5. Si la respuesta llega con `estado = COMPLETO`, mostrar la pantalla de éxito (mismo diseño).
6. Barra de progreso y pasos del wizard calculados con `bloqueActual/totalBloques`.
7. Quitar `MAX_ACCESSES`, cálculo de puntaje y `localStorage` de respuestas.
8. Al reingresar, `GET /cuestionarios/{nro}/activo` retoma el bloque pendiente; si el cuestionario ya está
   completo/vencido, el 409 del backend se muestra en la tarjeta “ACCESO NO DISPONIBLE”.

Aceptación: responder los 2 bloques del seed hasta COMPLETO; el orden de mérito del consultor refleja el
puntaje.

### F6 — Salidas (CU028 y CU027)

1. Orden de mérito: búsqueda `GET /api/puestos?codigo=&nombre=&empresa=`; seleccionar puesto; cargar
   evaluaciones con `GET /api/evaluaciones?idPuesto=`; “TODAS” ⇒ `idsEvaluaciones: []`; emitir con
   `POST /orden-merito`.
2. Render del informe con las tres listas del DTO (secciones 01/02/03 en el mismo estilo); KPIs desde los
   largos de las listas; “Exportar CSV” se arma con el DTO; “Imprimir” sigue usando `window.print()`.
3. Ajustar la tabla de mérito a `CandidatoMeritoDTO` (sin “N° candidato” ni id de evaluación).
4. Nuevo panel “Reporte comparativo” (CU027): selectores de puesto y candidato (candidatos desde el orden
   de mérito del puesto), `GET /evaluaciones/reporte-comparativo`, tabla “Competencia / Ponderación
   requerida / Puntaje obtenido”. Si responde 409, mostrar el mensaje literal.
5. Overview: reemplazar métricas demo por conteos de API (candidatos, puestos, preguntas activas) y
   evaluaciones por puesto con `cantidadCandidatos/cantidadCompletos`.

Aceptación: informe con aprobados/no aprobados/otros correcto, CSV descargable y reporte comparativo
coherente con los puntajes del portal.

### F7 — Limpieza, pruebas y documentación

1. Eliminar `lib/demo-data.ts` y todo import asociado; quitar `localStorage` de dominio.
2. Revisar que ninguna pantalla construya IDs locales (`cmp-…`, `pos-…`, `EV-…`, `makeKey`).
3. `npm run lint` (tsc) y `npm run build`.
4. Prueba E2E manual (sección 6) con backend recién iniciado.
5. Actualizar `frontend/README.md`: credenciales del seed, variables de entorno y estado “integrado”.
6. Ajuste mínimo de backend (único cambio pedido): filtrar `eliminado = false` en
   `CandidatosDAOImpl.buscarCandidatos` para que CU025, paso 1 y CU006, listado no ofrezcan candidatos con
   baja lógica. Sin cambios de contrato.

---

## 5. Mapa pantalla → endpoints

| Sección / pantalla | Endpoints |
| :-- | :-- |
| Login consultor | `POST /auth/login`, `GET /auth/sesion`, `POST /auth/logout` |
| Overview | `GET /candidatos`, `GET /puestos`, `GET /preguntas`, `GET /evaluaciones?idPuesto=` |
| Importar candidatos | `POST /candidatos/importar-archivo`, `GET /candidatos` |
| Puestos | `GET/POST/PUT/DELETE /puestos`, `GET /puestos/{id}`, `GET/POST /empresas`, `GET /competencias` |
| Competencias | `GET/POST/PUT/DELETE /competencias`, `GET /factores` (conteo) |
| Factores | `GET/POST/PUT/DELETE /factores`, `GET /competencias` |
| Preguntas | `GET/POST/PUT/DELETE /preguntas`, `GET /factores`, `GET /opciones-respuesta` |
| Opciones de respuesta | `GET/POST/PUT/DELETE /opciones-respuesta` |
| Evaluar candidatos | `GET /candidatos`, `GET /puestos`, `POST /evaluaciones/validar-cuestionarios`, `GET /puestos/{id}/condiciones-factores`, `POST /evaluaciones/claves`, `POST /evaluaciones`, `POST /evaluaciones/exportar-claves` |
| Orden de mérito | `GET /puestos`, `GET /evaluaciones?idPuesto=`, `POST /evaluaciones/orden-merito` |
| Reporte comparativo | `GET /puestos`, `POST /evaluaciones/orden-merito` (candidatos), `GET /evaluaciones/reporte-comparativo` |
| Portal candidato | `POST /auth/candidato`, `GET /cuestionarios/{nro}/activo`, `POST /cuestionarios/{id}/iniciar`, `PUT /cuestionarios/{id}/respuestas` |

---

## 6. Prueba E2E de aceptación

1. Backend limpio (`./mvnw spring-boot:run`, perfil dev) + frontend (`npm run dev`).
2. Login consultor con `docente` y contraseña del `.properties`; recargar y verificar sesión.
3. Puestos: ver `ANALISTA DE RRHH`; crear un puesto con empresa existente; intentar uno con empresa
   inexistente y ver el 409.
4. Competencias/Factores/Opciones/Preguntas: alta de una pregunta con ponderaciones que sumen 10; intentar
   una que sume 9 y ver los errores.
5. Importar un CSV con 2 candidatos (uno nuevo, uno existente) y verificar el resumen; importar uno con una
   fila inválida y verificar que no se aplica nada.
6. Evaluar: buscar `C-1`, validar, elegir puesto, generar claves, crear evaluación, descargar Excel.
7. Portal: ingresar con `DNI` + `30111222` + clave del Excel, responder los bloques, ver éxito.
8. Consultor: recargar, ver la evaluación con 1 completo; emitir orden de mérito (TODAS) y verlo en la
   sección 01; emitir reporte comparativo de `C-1`.
9. Cerrar sesión; verificar que las rutas protegidas redirigen al login.

---

## 7. Riesgos y notas abiertas

- **Tokens en `localStorage`**: aceptable para el TP; la sesión además vence a las 8 h o al reiniciar el
  backend (datos en memoria).
- **Claves no persistentes antes del alta**: si el usuario recarga en el paso 3, se regeneran claves; no se
  envía nada al backend hasta “Finalizar”.
- **`GET /api/candidatos` sin `eliminado`**: resuelto con el filtro `c.eliminado = false` en
  `CandidatosDAOImpl.buscarCandidatos`; el DTO sigue sin exponer el campo.
- **`nombreArchivoExcel` del export**: el backend usa la primera evaluación del puesto como nombre; el
  contenido corresponde a las claves enviadas.
- **CU033**: queda como demo local; no hay endpoint (fuera de alcance declarado).
- **CU007**: no se integra (fuera de alcance del backend); la exportación CSV de mérito sigue siendo del
  frontend.
