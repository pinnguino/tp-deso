# TP Desarrollo de Software — Capit@l Humano

Sistema de evaluación de candidatos para la consultora de RR. HH. "Capit@l Humano": gestiona puestos,
competencias, factores, preguntas y opciones de respuesta; evalúa candidatos mediante cuestionarios y emite
reportes (comparativo y orden de mérito).

Las fuentes de verdad de análisis y diseño están en `docs/` y las decisiones de integración en `plan.md`.

## Stack

- Java 25 y Spring Boot 4.2 (Maven Wrapper `./mvnw`)
- Spring Data JPA + H2 en memoria
- Lombok, Apache POI (exportación `.xls`), `spring-security-crypto` (BCrypt)
- Patrón DAO (interfaces en `dao/`, implementaciones en `dao/impl/`) y lógica de negocio en `servicios/`
- API REST en `api/`

## Requisitos

- JDK 25
- No hace falta tener Maven instalado: se usa `./mvnw`

## Correr las pruebas

```bash
./mvnw verify          # compila, corre todos los tests (unitarios + integración H2) y empaqueta
./mvnw test            # sólo tests
```

Suites puntuales:

```bash
./mvnw test -Dtest=FlujoIntegracionTest      # flujo de servicio + DAO sobre H2
./mvnw test -Dtest=FlujoApiIntegracionTest   # flujo de la API sobre H2 (login, carga y consulta)
./mvnw test -Dtest=GestorPreguntasTest
```

Reporte de cobertura (JaCoCo):

```bash
./mvnw org.jacoco:jacoco-maven-plugin:0.8.14:prepare-agent test org.jacoco:jacoco-maven-plugin:0.8.14:report
# abrir target/site/jacoco/index.html
```

## Levantar la API

1. Copiar el archivo de ejemplo del perfil de desarrollo y completar las contraseñas
   (ese archivo **no** se versiona):

   ```bash
   cp src/main/resources/application-dev.properties.example src/main/resources/application-dev.properties
   ```

   Usuarios iniciales: `sgallardo`, `kkerke`, `fdeibe` (CANDIDATO) y `docente` (CONSULTOR). Un usuario con
   contraseña vacía no se crea.

2. Arrancar con el perfil de desarrollo:

   ```bash
   ./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
   ```

   La API queda en `http://localhost:8080`.

   Para arrancar sin usuarios iniciales: `./mvnw spring-boot:run`.

> La base es H2 **en memoria** (`jdbc:h2:mem:capitallumano`): las tablas se crean solas al arrancar y todos
> los datos se pierden al detener la aplicación. Los usuarios del perfil dev se recrean en cada arranque.

Parámetros configurables en `src/main/resources/application.properties`:

| Propiedad | Valor | Origen |
| :-- | :-- | :-- |
| `app.sesion.duracion-horas` | 8 | Decisión del equipo; no figura en la documentación |
| `app.cuestionario.cantidad-maxima-accesos` | 3 | Decisión del equipo; no figura en la documentación |
| `app.cuestionario.tiempo-maximo-completar-minutos` | 60 | Decisión del equipo; no figura en la documentación |
| `app.cuestionario.tiempo-maximo-activo-minutos` | 120 | Decisión del equipo; no figura en la documentación |
| `app.cuestionario.preguntas-por-bloque` | 5 | Decisión del equipo; no figura en la documentación |

## Autenticación

1. `POST /api/auth/login` devuelve `{"token":"..."}` (CU001).
2. El resto de los endpoints exigen el header `Authorization: Bearer <token>`.

La sesión se guarda en memoria y vence a las 8 horas; un token inexistente o vencido devuelve **401**.

El candidato **no** usa token: se identifica con `POST /api/auth/candidato` (tipo y número de documento y clave)
y recibe directamente su cuestionario (CU001, paso 3.A).

## Endpoints

Base: `http://localhost:8080`. Todos los ejemplos asumen `TOKEN` con el valor devuelto por el login.

| CU | Método | Ruta | Cuerpo / parámetros |
| :-- | :-- | :-- | :-- |
| 001 | POST | `/api/auth/login` | `{usuario, contrasenia}` → `{token}` |
| 001 | POST | `/api/auth/candidato` | `{tipoDocumento, nroDocumento, clave}` → cuestionario |
| 006 | POST | `/api/candidatos/importar` | `{rutaArchivo}` → creados/actualizados/eliminados |
| 006 | GET | `/api/candidatos` | `?apellido=&nombre=&nroCandidato=` |
| 008 | GET | `/api/puestos` | `?codigo=&nombre=&empresa=` |
| 009 | POST | `/api/puestos` | `PuestoDTO` (incluye competencias) |
| 012 | GET | `/api/competencias` | `?nombre=` |
| 013 | POST | `/api/competencias` | `{codigo, nombre, descripcion, tipo}` |
| 017 | POST | `/api/factores` | `{codigo, nombre, descripcion, nroOrden, nombreCompetencia}` |
| 020 | GET | `/api/preguntas` | `?competencia=&factor=&nombre=` |
| 021 | POST | `/api/preguntas` | `PreguntaDTO` con `respuestas[{orden, ponderacion}]` |
| 022 | PUT | `/api/preguntas` | `PreguntaDTO` con `id` |
| 023 | DELETE | `/api/preguntas/{id}` | `?usuario=` (queda en la auditoría) |
| 025 | POST | `/api/evaluaciones/validar-cuestionarios` | lista de `CandidatoAEvaluarDTO` |
| 025 | POST | `/api/evaluaciones/claves` | lista de `CandidatoAEvaluarDTO` → claves |
| 025 | POST | `/api/evaluaciones` | `{idPuesto, claves[]}` → `{idEvaluacion}` |
| 025 | GET | `/api/puestos/{id}/competencias` | — |
| 025 | GET | `/api/puestos/{id}/condiciones-factores` | — |
| 026 | GET | `/api/cuestionarios/{nroCandidato}/activo` | sin token |
| 026 | POST | `/api/cuestionarios/{id}/iniciar` | sin token |
| 026 | PUT | `/api/cuestionarios/{id}/respuestas` | `{idPregunta: idOpcionDeRespuesta}` sin token |
| 028 | POST | `/api/evaluaciones/orden-merito` | `{idPuesto, idsEvaluaciones[]}` |
| 029 | POST | `/api/opciones-respuesta` | `{nombre, descripcion, items[{orden, descripcion}]}` |

### Códigos de respuesta

| Código | Cuándo |
| :-- | :-- |
| 200 | Consulta o modificación correcta |
| 201 | Alta correcta |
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
  -d '{"codigo":"C1","nombre":"TRABAJO EN EQUIPO","descripcion":"TRABAJO CON OTROS"}'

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
curl -s localhost:8080/api/preguntas -H "Authorization: Bearer $TOKEN"

# 7. Importar candidatos (CU006)
cat > /tmp/candidatos.csv <<'CSV'
Nro candidato;Apellido;Nombre;Nro documento;Tipo documento;Fecha de nacimiento;Género;Nacionalidad;Email;Escolaridad;Eliminado
C-1;PEREZ;ANA;30111222;DNI;1990-05-10;M;ARGENTINA;ana@test.com;UNIVERSITARIO;false
CSV
curl -s -X POST localhost:8080/api/candidatos/importar \
  -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"rutaArchivo":"/tmp/candidatos.csv"}'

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
4. Ejecutar primero **CU001 › Login**: el script de la request guarda el token en la variable `token` de la
   colección.
5. Ejecutar el resto de las requests: ya envían `Authorization: Bearer {{token}}`.
6. Si el token vence (8 horas) o reiniciaste la app, volver a ejecutar **Login**.

Los cuerpos de ejemplo usan ids reales sólo si cargaste los datos en el orden de la colección (competencia →
factor → opción → pregunta). Si la base está vacía, los ids `1`, `2`, etc. todavía no existen y las altas
devuelven 400/409; cargá primero los datos base.

## Estructura del proyecto

```text
src/main/java/com/utn/deso/tp/
├── api/            <- controladores REST, manejo de errores y control de sesión
├── config/         <- configuración de la aplicación y de los interceptores
├── servicios/      <- gestores (lógica de negocio) y autenticación
├── dao/            <- interfaces DAO e implementaciones (dao/impl)
├── dto/            <- objetos de transferencia
├── entidad/        <- entidades JPA
└── excepciones/    <- ReglaNegocioException y ValidacionException
```

## Casos de uso

Implementados en servicio y API: CU001, CU006, CU008, CU009, CU012, CU013, CU017, CU020, CU021, CU022, CU023,
CU025, CU026, CU027, CU028, CU029, CU030, CU031 y CU032.

## Limitaciones y desviaciones conocidas

- **No hay frontend Next.js**: el repositorio contiene sólo el backend y la API REST (requisitos 3 y 9 de
  `docs/enunciado-deso.md` quedan pendientes).
- **CU024** implementa sólo las extensiones de alta, modificación y baja de opciones de respuesta (CU029, CU030 y
  CU031); la búsqueda de opciones por nombre no está implementada porque el diagrama de clases no define el
  método.
- **CU033** (generar pregunta con IA) figura en el diagrama de clases pero no está implementado: es opcional en
  el enunciado.
- **Autenticación local con BCrypt** (`ServicioAutenticacionBD`) en lugar del LDAP que menciona CU001, paso 5.
- **Vigencia de sesión de 8 horas** y parámetros `app.cuestionario.*`: valores definidos por el equipo, sin
  respaldo en la documentación.
- **La API no expone** las bajas ni modificaciones de puestos, competencias, factores y opciones de respuesta
  (CU010, CU011, CU014, CU015, CU018, CU019, CU030 y CU031): existen como métodos de servicio, pero no tienen
  endpoint.
- **El alta de puesto (CU009) exige una empresa existente** y no hay endpoint ni datos iniciales de empresas; en
  una base vacía devuelve 409 `"La empresa indicada no existe"`.

Detalle completo de las decisiones en `plan.md`.
