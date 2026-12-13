# TP Desarrollo de Software — Capit@l Humano

Sistema de evaluación de candidatos para la consultora de RR. HH. "Capit@l Humano": gestiona puestos,
competencias, factores, preguntas y opciones de respuesta; evalúa candidatos mediante cuestionarios y emite
reportes (comparativo y orden de mérito).

Las fuentes de verdad de análisis y diseño están en `docs/` y las decisiones de integración en
`docs/plan-integracion-frontend-backend.md`. El contrato de la API para el frontend está en
`api/docs/contrato-api-frontend.md`.

## Stack

- Java 25 y Spring Boot 4.2 (Maven Wrapper `./mvnw`)
- Spring Data JPA + H2 en memoria
- Lombok, Apache POI (exportación `.xls`), `spring-security-crypto` (BCrypt)
- Patrón DAO (interfaces en `dao/`, implementaciones en `dao/impl/`) y lógica de negocio en `servicios/`
- API REST en `api/`
- Frontend Next.js 15 + React 19 + TypeScript en `frontend/` (integración completa con la API)
- Datos de ejemplo automáticos en el perfil `dev` (`CargadorDatosIniciales`)

## Requisitos

- JDK 25
- No hace falta tener Maven instalado: se usa `./mvnw`
- Node.js 20 o superior y npm (frontend)

## Correr las pruebas

```bash
./mvnw verify          # compila, corre todos los tests (unitarios + integración H2) y empaqueta
./mvnw test            # sólo tests
```

Suites puntuales:

```bash
./mvnw test -Dtest=FlujoIntegracionTest      # flujo de servicio + DAO sobre H2
./mvnw test -Dtest=FlujoApiIntegracionTest   # flujo de la API sobre H2
./mvnw test -Dtest=FlujoCompletoTest         # flujo end-to-end: evaluación, cuestionario y orden de mérito
./mvnw test -Dtest=GestorPreguntasTest
```

Reporte de cobertura (JaCoCo):

```bash
./mvnw org.jacoco:jacoco-maven-plugin:0.8.14:prepare-agent test org.jacoco:jacoco-maven-plugin:0.8.14:report
# abrir target/site/jacoco/index.html
```

La cobertura supera el 80% en al menos tres gestores de la capa de servicio: `GestorEvaluacion`,
`GestorPreguntas` y `GestorDePuestos`.

## Levantar la API

1. Copiar el archivo de ejemplo del perfil de desarrollo y completar las contraseñas
   (ese archivo **no** se versiona):

   ```bash
   cp src/main/resources/application-dev.properties.example src/main/resources/application-dev.properties
   ```

   Usuarios iniciales: `sgallardo`, `kkerke`, `fdeibe` (CANDIDATO) y `docente` (CONSULTOR). Un usuario con
   contraseña vacía no se crea.

2. Arrancar la aplicación (el perfil `dev` ya está activo en `application.properties`):

   ```bash
   ./mvnw spring-boot:run
   ```

   La API queda en `http://localhost:8080` y el frontend local puede consumirla desde
   `http://localhost:3000` (CORS habilitado).

   Para arrancar sin usuarios ni datos iniciales: `./mvnw spring-boot:run -Dspring-boot.run.profiles=prod`.

> La base es H2 **en memoria** (`jdbc:h2:mem:capitallumano`): las tablas se crean solas al arrancar y todos
> los datos se pierden al detener la aplicación. Los datos de ejemplo del perfil dev se recrean en cada arranque.

### Datos iniciales de dev

`CargadorDatosIniciales` carga de forma idempotente:

| Dato | Valores |
| :-- | :-- |
| Empresas | `CAPITAL HUMANO`, `ACME` |
| Competencias | `TRABAJO EN EQUIPO`, `COMUNICACION` |
| Factores | `TRABAJO EN EQUIPO 1`, `TRABAJO EN EQUIPO 2`, `COMUNICACION 1`, `COMUNICACION 2` |
| Opción de respuesta | `ESCALA DE FRECUENCIA` con `NUNCA`, `A VECES`, `CASI SIEMPRE`, `SIEMPRE` |
| Preguntas | 2 por factor, ponderaciones 1, 2, 3 y 4 |
| Puesto | `ANALISTA DE RRHH` (`P001`) en `CAPITAL HUMANO` |
| Candidatos | `C-1` / `30111222` / `CAND0001`, `C-2` / `30222333` / `CAND0002`, `C-3` / `30333444` / `CAND0003` |
| Evaluación | Una evaluación activa con un cuestionario por candidato |

Los `id` son generados por la base: el frontend debe descubrirlos con los endpoints de consulta y no
asumirlos. Las claves de ingreso de los candidatos sí son fijas para facilitar las pruebas.

## Levantar el frontend

El frontend vive en `frontend/` y consume la API real (sin datos de demostración). Detalle completo en
`frontend/README.md`.

```bash
cd frontend
npm install
cp .env.example .env.local     # NEXT_PUBLIC_API_BASE_URL=http://localhost:8080/api
npm run dev                    # http://localhost:3000
```

La API debe estar corriendo con el perfil `dev` (CORS habilitado para `localhost:3000`). Credenciales del seed:

| Perfil | Credenciales |
| :-- | :-- |
| Consultor | usuario `docente`, contraseña definida en `application-dev.properties` (entorno de este TP: `capital2026`) |
| Candidato | `DNI 30111222` + clave `CAND0001` (también `30222333`/`CAND0002` y `30333444`/`CAND0003`) |

## Autenticación

1. `POST /api/auth/login` devuelve `{"token":"...","usuario":"DOCENTE","tipoUsuario":"CONSULTOR"}` (CU001).
2. El resto de los endpoints exigen el header `Authorization: Bearer <token>`.
3. `GET /api/auth/sesion` devuelve los datos de la sesión vigente.
4. `POST /api/auth/logout` cierra la sesión y devuelve **204**.

La sesión se guarda en memoria y vence a las 8 horas; un token inexistente o vencido devuelve **401**.

El candidato **no** usa token: se identifica con `POST /api/auth/candidato` (tipo y número de documento y clave)
y recibe directamente su cuestionario (CU001, paso 3.A).

## Endpoints

Base: `http://localhost:8080`. Todos los ejemplos asumen `TOKEN` con el valor devuelto por el login.

| CU | Método | Ruta | Cuerpo / parámetros |
| :-- | :-- | :-- | :-- |
| 001 | POST | `/api/auth/login` | `{usuario, contrasenia}` → `{token, usuario, tipoUsuario}` |
| 001 | GET | `/api/auth/sesion` | Header `Authorization` → `{token, usuario, tipoUsuario}` |
| 001 | POST | `/api/auth/logout` | Header `Authorization` → 204 |
| 001 | POST | `/api/auth/candidato` | `{tipoDocumento, nroDocumento, clave}` → cuestionario |
| 006 | POST | `/api/candidatos/importar` | `{rutaArchivo}` → creados/actualizados/eliminados |
| 006 | POST | `/api/candidatos/importar-archivo` | `multipart/form-data` con el campo `archivo` |
| 006 | GET | `/api/candidatos` | `?apellido=&nombre=&nroCandidato=` |
| 008 | GET | `/api/puestos` | `?codigo=&nombre=&empresa=` |
| 009 | POST | `/api/puestos` | `PuestoDTO` (incluye competencias) |
| 010 | GET | `/api/puestos/{id}` | `PuestoDTO` completo con competencias |
| 010 | PUT | `/api/puestos` | `PuestoDTO` con `id` |
| 011 | DELETE | `/api/puestos/{id}` | — |
| 012 | GET | `/api/competencias` | `?nombre=` |
| 013 | POST | `/api/competencias` | `{codigo, nombre, descripcion, tipo}` |
| 014 | PUT | `/api/competencias` | `CompetenciaDTO` con `id` |
| 015 | DELETE | `/api/competencias/{id}` | — |
| 016 | GET | `/api/factores` | `?competencia=&nombre=` |
| 017 | POST | `/api/factores` | `{codigo, nombre, descripcion, nroOrden, nombreCompetencia}` |
| 018 | PUT | `/api/factores` | `FactorDTO` con `id` |
| 019 | DELETE | `/api/factores/{id}` | — |
| 020 | GET | `/api/preguntas` | `?competencia=&factor=&nombre=` |
| 021 | POST | `/api/preguntas` | `PreguntaDTO` con `respuestas[{orden, ponderacion}]` |
| 022 | PUT | `/api/preguntas` | `PreguntaDTO` con `id` |
| 023 | DELETE | `/api/preguntas/{id}` | — |
| 024 | GET | `/api/opciones-respuesta` | `?nombre=` |
| 029 | POST | `/api/opciones-respuesta` | `{nombre, descripcion, items[{orden, descripcion}]}` |
| 030 | PUT | `/api/opciones-respuesta` | `OpcionDeRespuestaDTO` con `id` |
| 031 | DELETE | `/api/opciones-respuesta/{id}` | — |
| 025 | POST | `/api/evaluaciones/validar-cuestionarios` | lista de `CandidatoAEvaluarDTO` |
| 025 | POST | `/api/evaluaciones/claves` | lista de `CandidatoAEvaluarDTO` → claves |
| 025 | POST | `/api/evaluaciones` | `{idPuesto, claves[]}` → `{idEvaluacion}` |
| 025 | POST | `/api/evaluaciones/exportar-claves` | `{idPuesto, claves[]}` → archivo `.xls` |
| 025 | GET | `/api/puestos/{id}/competencias` | — |
| 025 | GET | `/api/puestos/{id}/condiciones-factores` | — |
| 026 | GET | `/api/cuestionarios/{nroCandidato}/activo` | sin token |
| 026 | POST | `/api/cuestionarios/{id}/iniciar` | sin token |
| 026 | PUT | `/api/cuestionarios/{id}/respuestas` | `{idPregunta: idItemRespuesta}` sin token |
| 027 | GET | `/api/evaluaciones/reporte-comparativo` | `?idPuesto=&nroCandidato=` |
| 028 | GET | `/api/evaluaciones` | `?idPuesto=` |
| 028 | POST | `/api/evaluaciones/orden-merito` | `{idPuesto, idsEvaluaciones[]}` |
| Soporte | GET | `/api/empresas` | — |
| Soporte | POST | `/api/empresas` | `{razonSocial, cuit}` |

Las bajas (CU011, CU015, CU019, CU023 y CU031) toman el usuario directamente de la sesión para la auditoría;
no se envía `?usuario=`.

CU032 no expone endpoint: una tarea programada revisa los cuestionarios vencidos cada
`app.cuestionario.finalizacion-ms` (5 minutos por defecto).

### Códigos de respuesta

| Código | Cuándo |
| :-- | :-- |
| 200 | Consulta o modificación correcta |
| 201 | Alta correcta |
| 204 | Logout correcto |
| 400 | `{"errores":["..."]}`: faltan datos o no cumplen las validaciones de la especificación |
| 401 | Sesión no iniciada o vencida; en el login, credenciales inválidas |
| 409 | `{"mensaje":"..."}`: regla de negocio (duplicados, registro en uso, no existe) |

### Flujo de ejemplo con curl

```bash
# 1. Login (guardar el token)
curl -s -X POST localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"usuario":"docente","contrasenia":"TU_CLAVE"}'
TOKEN="pegar-el-token"

# 2. Competencia (CU013)
curl -s -o /dev/null -w '%{http_code}\n' -X POST localhost:8080/api/competencias \
  -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"codigo":"C1","nombre":"TRABAJO EN EQUIPO","descripcion":"TRABAJO CON OTROS","tipo":"ACTITUDINAL"}'

# 3. Factor de esa competencia (CU017)
curl -s -o /dev/null -w '%{http_code}\n' -X POST localhost:8080/api/factores \
  -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"codigo":"F1","nombre":"COMUNICACION","descripcion":"COMUNICACION EFECTIVA","nroOrden":1,"nombreCompetencia":"TRABAJO EN EQUIPO"}'

# 4. Opción de respuesta (CU029): las ponderaciones de la pregunta se cargan por orden
curl -s -o /dev/null -w '%{http_code}\n' -X POST localhost:8080/api/opciones-respuesta \
  -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"nombre":"ESCALA","descripcion":"ESCALA DE FRECUENCIA","items":[{"orden":1,"descripcion":"NUNCA"},{"orden":2,"descripcion":"SIEMPRE"}]}'

# 5. Pregunta (CU021): las ponderaciones deben sumar exactamente 10
curl -s -o /dev/null -w '%{http_code}\n' -X POST localhost:8080/api/preguntas \
  -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"nombre":"P1","enunciado":"¿TRABAJA EN EQUIPO?","idFactor":1,"idOpcionRespuesta":1,"respuestas":[{"orden":1,"ponderacion":4.0},{"orden":2,"ponderacion":6.0}]}'

# 6. Consulta (CU020)
curl -s "localhost:8080/api/preguntas?factor=COMUNICACION" -H "Authorization: Bearer $TOKEN"

# 7. Importar candidatos desde el navegador (CU006, multipart)
cat > /tmp/candidatos.csv <<'CSV'
Nro candidato;Apellido;Nombre;Nro documento;Tipo documento;Fecha de nacimiento;Género;Nacionalidad;Email;Escolaridad;Eliminado
C-1;PEREZ;ANA;30111222;DNI;1990-05-10;M;ARGENTINA;ana@test.com;UNIVERSITARIO;false
CSV
curl -s -X POST localhost:8080/api/candidatos/importar-archivo \
  -H "Authorization: Bearer $TOKEN" -F 'archivo=@/tmp/candidatos.csv'

# 8. Sin sesión: 401
curl -s -o /dev/null -w '%{http_code}\n' localhost:8080/api/preguntas
```

## Probar con Postman

En la carpeta `postman/` hay dos archivos listos para importar:

- `tp-capitallumano.postman_collection.json`: todas las requests agrupadas por caso de uso.
- `entorno-local.postman_environment.json`: variables `baseUrl`, `usuario` y `contrasenia`.

Pasos:

1. Postman → **Import** → seleccionar los dos archivos.
2. Elegir el entorno **TP Capit@l Humano — local** en el selector de arriba a la derecha.
3. Editar la variable `contrasenia` con la clave que cargaste en `application-dev.properties`.
4. Ejecutar primero **CU001 › Login**: el script de la request guarda el token, el usuario y el tipo de usuario
   en variables de la colección.
5. Ejecutar el resto de las requests: ya envían `Authorization: Bearer {{token}}`.
6. Si el token vence (8 horas) o reiniciaste la app, volver a ejecutar **Login**.

## Scripts de base de datos

La carpeta `src/main/resources/db/` contiene los scripts para la entrega:

- `schema.sql`: creación de tablas.
- `datos-iniciales.sql`: datos de ejemplo.

El seed automático del perfil dev es `CargadorDatosIniciales`; los scripts quedan como respaldo para recrear
la base en otra instancia. El script de datos incluye los usuarios de ejemplo con las claves del entorno
local (`deso2026`); si se cambia la contraseña, hay que regenerar los hashes.

## Estructura del proyecto

```text
src/main/java/com/utn/deso/tp/
├── api/            <- controladores REST, manejo de errores y control de sesión
├── config/         <- configuración web, CORS, tareas programadas y cuestionario
├── servicios/      <- gestores (lógica de negocio), autenticación y seed de dev
├── dao/            <- interfaces DAO e implementaciones (dao/impl)
├── dto/            <- objetos de transferencia
├── entidad/        <- entidades JPA
└── excepciones/    <- ReglaNegocioException y ValidacionException
```

## Casos de uso

Implementados en servicio y API: CU001, CU006, CU008 a CU028 (incluidos CU024 con búsqueda, CU025 con
exportación Excel, CU027 y CU032) y CU029 a CU031.

- **CU007** (exportar resultados) no está expuesto por API: no figura en la lista obligatoria de
  `docs/enunciado-deso.md`.
- **CU033** (generar pregunta con IA) no está implementado: es opcional en el enunciado.

## Limitaciones y desviaciones conocidas

- **Frontend integrado**: `frontend/` consume la API real para CU001, CU006, CU008–CU010, CU012/CU013,
  CU016/CU017, CU020–CU025 y CU026–CU028. CU007 y CU033 siguen fuera de alcance (ver `frontend/README.md`).
- **Autenticación local con BCrypt** (`ServicioAutenticacionBD`) en lugar del LDAP que menciona CU001, paso 5.
- **Vigencia de sesión de 8 horas** y parámetros `app.cuestionario.*`: valores definidos por el equipo, sin
  respaldo en la documentación.
- **Sin validación de rol en el backend**: el login devuelve `tipoUsuario` para que el frontend oculte menús;
  los endpoints de candidato no usan token y los de consultor sólo exigen sesión.
- **H2 en memoria**: los datos se pierden al detener la aplicación.

Detalle completo de las decisiones en `docs/plan-integracion-frontend-backend.md`.
