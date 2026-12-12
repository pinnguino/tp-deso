# Contrato de API para el frontend Next.js

Documento de integración para el agente que construya el frontend. Describe el backend disponible, los
endpoints, los cuerpos de request/response, las validaciones y el flujo esperado para cada caso de uso.

## 1. Alcance

El backend implementa los casos de uso obligatorios y los necesarios para operarlos:

- CU001 Autenticar usuario
- CU006 Importar candidatos
- CU008 Gestionar puestos
- CU009 Dar de alta puesto
- CU010 Modificar puesto
- CU011 Dar de baja puesto
- CU012 Gestionar competencias
- CU013 Dar de alta competencia
- CU014 Modificar competencia
- CU015 Dar de baja competencia
- CU016 Gestionar factores
- CU017 Dar de alta factor
- CU018 Modificar factor
- CU019 Dar de baja factor
- CU020 Gestionar preguntas
- CU021 Dar de alta pregunta
- CU022 Modificar pregunta
- CU023 Dar de baja pregunta
- CU024 Gestionar opciones de respuesta
- CU025 Evaluar candidatos
- CU026 Completar cuestionario
- CU027 Emitir reporte comparativo
- CU028 Emitir orden de mérito
- CU029 Dar de alta opción de respuesta
- CU030 Modificar opción de respuesta
- CU031 Dar de baja opción de respuesta
- CU032 Finalizar cuestionarios (tarea programada, sin endpoint)

Quedan fuera: CU007 (exportar resultados) y CU033 (generar pregunta con IA, opcional).

## 2. Cómo levantar el backend

```bash
cp src/main/resources/application-dev.properties.example src/main/resources/application-dev.properties
# completar app.usuarios-iniciales.docente.contrasenia
./mvnw spring-boot:run
```

- Base URL: `http://localhost:8080`
- El perfil `dev` carga datos de ejemplo automáticamente.
- Base H2 en memoria: al reiniciar se pierden los datos y se vuelven a cargar los de ejemplo.
- Consola H2: `http://localhost:8080/h2-console`, JDBC URL `jdbc:h2:mem:capitallumano`, usuario `sa`, sin
  contraseña.

### Datos de ejemplo

| Dato | Valores |
| :-- | :-- |
| Empresas | `CAPITAL HUMANO`, `ACME` |
| Competencias | `TRABAJO EN EQUIPO`, `COMUNICACION` |
| Factores | `TRABAJO EN EQUIPO 1`, `TRABAJO EN EQUIPO 2`, `COMUNICACION 1`, `COMUNICACION 2` |
| Opción | `ESCALA DE FRECUENCIA` (`NUNCA`, `A VECES`, `CASI SIEMPRE`, `SIEMPRE`) |
| Preguntas | 2 por factor, ponderaciones 1, 2, 3 y 4 |
| Puesto | `ANALISTA DE RRHH` (`P001`) en `CAPITAL HUMANO` |
| Candidatos | `C-1` / `30111222` / `CAND0001`, `C-2` / `30222333` / `CAND0002`, `C-3` / `30333444` / `CAND0003` |
| Evaluación | Una evaluación activa con 3 cuestionarios |

Los `id` son autogenerados. El frontend debe obtenerlos de los endpoints de consulta; no debe hardcodearlos.

## 3. CORS y convenciones

- Origen permitido: `http://localhost:3000` y `http://127.0.0.1:3000`.
- Métodos: GET, POST, PUT, DELETE, OPTIONS.
- Headers permitidos: `Authorization`, `Content-Type`, `Accept`.
- JSON con `Content-Type: application/json` salvo la importación multipart.
- Fechas: `yyyy-MM-dd` para fechas de nacimiento; `yyyy-MM-ddTHH:mm:ss` para fechas/horas de evaluación y
  cuestionario.
- Búsquedas: todos los filtros usan el criterio **"contiene"**, salvo `nroCandidato` que es exacto.
- Mayúsculas: el backend normaliza a mayúsculas los datos literales de competencias, factores, opciones,
  preguntas y puestos. El frontend puede mostrar el valor devuelto.
- Ponderaciones: las preguntas exigen que la suma de ponderaciones sea exactamente `10`.

## 4. Autenticación (CU001)

### 4.1 Login del consultor

`POST /api/auth/login`

```json
{
  "usuario": "docente",
  "contrasenia": "deso2026"
}
```

Respuesta `200`:

```json
{
  "token": "4p_FPNyuNGMLNxBdRl5S8lN3PZHtUMjZDvTbVt2B1wA",
  "usuario": "DOCENTE",
  "tipoUsuario": "CONSULTOR"
}
```

- Guardar `token` para el header `Authorization: Bearer <token>`.
- Guardar `tipoUsuario` para ocultar menús de consultor.
- Credenciales inválidas: `401` con `{"mensaje":"El usuario o la contraseña no son válidos"}`.
- La sesión vence a las 8 horas o al reiniciar el backend.

### 4.2 Consultar sesión

`GET /api/auth/sesion` con `Authorization: Bearer <token>`.

Respuesta `200`: mismo objeto `{token, usuario, tipoUsuario}`. Si el token no existe o venció: `401`.

Útil al recargar la página para restaurar la sesión sin volver a pedir la contraseña.

### 4.3 Logout

`POST /api/auth/logout` con `Authorization: Bearer <token>`.

Respuesta `204` sin cuerpo. El frontend debe borrar el token y volver al login.

### 4.4 Login del candidato

`POST /api/auth/candidato`

```json
{
  "tipoDocumento": "DNI",
  "nroDocumento": "30111222",
  "clave": "CAND0001"
}
```

Respuesta `200`: un `CuestionarioDTO` (ver sección 7). El candidato **no** recibe token; los endpoints de
cuestionario no piden `Authorization`.

Error: `401` con `{"mensaje":"Los datos ingresados no son válidos o no existe un cuestionario para el Candidato"}`.

## 5. Datos maestros

### 5.1 Empresas (soporte para CU009)

`GET /api/empresas`

```json
[
  { "id": 1, "razonSocial": "CAPITAL HUMANO", "cuit": "30-11111111-1" },
  { "id": 2, "razonSocial": "ACME", "cuit": "30-22222222-2" }
]
```

`POST /api/empresas`

```json
{ "razonSocial": "NUEVA EMPRESA", "cuit": "30-33333333-3" }
```

- `201` si se crea.
- `400` con `{"errores":["El campo Razón Social es obligatorio", "El campo CUIT es obligatorio"]}` si falta
  alguno.
- `409` con `{"mensaje":"La empresa ya existe"}` si la razón social ya existe.

### 5.2 Competencias (CU012, CU013, CU014, CU015)

`GET /api/competencias?nombre=COMUN`

```json
[
  {
    "id": 2,
    "codigo": "C2",
    "nombre": "COMUNICACION",
    "descripcion": "COMUNICACION EFECTIVA",
    "tipo": "ACTITUDINAL"
  }
]
```

`POST /api/competencias`

```json
{
  "codigo": "C3",
  "nombre": "ANALISIS",
  "descripcion": "CAPACIDAD DE ANALISIS",
  "tipo": "TECNICA"
}
```

- `201` si se crea.
- `tipo` admite `TECNICA` o `ACTITUDINAL`.
- `400` con todos los campos faltantes como errores.
- `409` si el código y/o nombre ya existen.

`PUT /api/competencias`

```json
{
  "id": 3,
  "nombre": "ANALISIS AVANZADO",
  "descripcion": "CAPACIDAD DE ANALISIS AVANZADA"
}
```

El código no es editable. `200` si se modifica.

`DELETE /api/competencias/{id}`: `200` si se da de baja lógica; `409` si está en uso.

### 5.3 Factores (CU016, CU017, CU018, CU019)

`GET /api/factores?competencia=COMUNICACION&nombre=COMUNICACION`

```json
[
  {
    "id": 3,
    "codigo": "F3",
    "nombre": "COMUNICACION 1",
    "descripcion": "FACTOR COMUNICACION 1",
    "nroOrden": 1,
    "nombreCompetencia": "COMUNICACION"
  }
]
```

`POST /api/factores`

```json
{
  "codigo": "F5",
  "nombre": "NUEVO FACTOR",
  "descripcion": "DESCRIPCION",
  "nroOrden": 3,
  "nombreCompetencia": "COMUNICACION"
}
```

- `201` si se crea.
- `409` si el código y/o nombre ya existe, o si el `nroOrden` ya está ocupado en esa competencia.

`PUT /api/factores`

```json
{
  "id": 5,
  "nombre": "FACTOR MODIFICADO",
  "descripcion": "NUEVA DESCRIPCION",
  "nroOrden": 3,
  "nombreCompetencia": "COMUNICACION"
}
```

El código no es editable. `200` si se modifica.

`DELETE /api/factores/{id}`: `200` si se da de baja lógica. Elimina en cascada las preguntas del factor y audita
cada baja.

### 5.4 Opciones de respuesta (CU024, CU029, CU030, CU031)

`GET /api/opciones-respuesta?nombre=ESCALA`

```json
[
  {
    "id": 1,
    "nombre": "ESCALA DE FRECUENCIA",
    "descripcion": "ESCALA DE FRECUENCIA",
    "items": [
      { "id": 1, "orden": 1, "descripcion": "NUNCA", "ponderacion": null },
      { "id": 2, "orden": 2, "descripcion": "A VECES", "ponderacion": null },
      { "id": 3, "orden": 3, "descripcion": "CASI SIEMPRE", "ponderacion": null },
      { "id": 4, "orden": 4, "descripcion": "SIEMPRE", "ponderacion": null }
    ]
  }
]
```

`POST /api/opciones-respuesta`

```json
{
  "nombre": "ESCALA SI NO",
  "descripcion": "ESCALA DE DOS VALORES",
  "items": [
    { "orden": 1, "descripcion": "NO" },
    { "orden": 2, "descripcion": "SI" }
  ]
}
```

- `201` si se crea.
- El `orden` debe ser consecutivo desde 1.
- Las descripciones de los items no se pueden repetir.
- `409` si el nombre ya existe.

`PUT /api/opciones-respuesta`

```json
{
  "id": 2,
  "descripcion": "NUEVA DESCRIPCION",
  "items": [
    { "orden": 1, "descripcion": "NO" },
    { "orden": 2, "descripcion": "SI" }
  ]
}
```

El nombre es de solo lectura. No se pueden agregar ni quitar items, solo cambiar sus descripciones.

`DELETE /api/opciones-respuesta/{id}`: `200` si se da de baja lógica; `409` si está en uso por una pregunta.

### 5.5 Preguntas (CU020, CU021, CU022, CU023)

`GET /api/preguntas?competencia=&factor=&nombre=`

```json
[
  {
    "id": 1,
    "nombre": "P1",
    "enunciado": "PREGUNTA 1 DE COMUNICACION 1",
    "descripcion": null,
    "idFactor": 3,
    "idOpcionRespuesta": 1,
    "nombreCompetencia": "COMUNICACION",
    "nombreFactor": "COMUNICACION 1",
    "respuestas": [
      { "id": 1, "orden": 1, "descripcion": "NUNCA", "ponderacion": 1.0 },
      { "id": 2, "orden": 2, "descripcion": "A VECES", "ponderacion": 2.0 },
      { "id": 3, "orden": 3, "descripcion": "CASI SIEMPRE", "ponderacion": 3.0 },
      { "id": 4, "orden": 4, "descripcion": "SIEMPRE", "ponderacion": 4.0 }
    ]
  }
]
```

`POST /api/preguntas`

```json
{
  "nombre": "P3",
  "enunciado": "¿COMUNICA SUS IDEAS?",
  "descripcion": "PREGUNTA DE COMUNICACION",
  "idFactor": 3,
  "idOpcionRespuesta": 1,
  "respuestas": [
    { "orden": 1, "ponderacion": 1.0 },
    { "orden": 2, "ponderacion": 2.0 },
    { "orden": 3, "ponderacion": 3.0 },
    { "orden": 4, "ponderacion": 4.0 }
  ]
}
```

Reglas:

- Nombre, enunciado, factor y opción de respuesta son obligatorios.
- Debe haber una ponderación por cada item de la opción de respuesta.
- Las ponderaciones deben ser mayores o iguales a 0 y sumar exactamente `10`.
- `409` si ya existe una pregunta con el mismo nombre o enunciado en ese factor.
- `409` si el factor o la opción no existen o fueron eliminados.

`PUT /api/preguntas`

Mismo cuerpo que el alta más `"id": 1`. Competencia y factor son de solo lectura. `200` si se modifica.

`DELETE /api/preguntas/{id}`: `200` si se da de baja lógica. El usuario se toma de la sesión.

### 5.6 Puestos (CU008, CU009, CU010, CU011)

`GET /api/puestos?codigo=&nombre=&empresa=`

Respuesta resumida (sin competencias):

```json
[
  {
    "id": 1,
    "codigo": "P001",
    "nombrePuesto": "ANALISTA DE RRHH",
    "descripcion": "PUESTO DE ANALISIS DE RRHH",
    "empresa": "CAPITAL HUMANO",
    "competencias": []
  }
]
```

`GET /api/puestos/{id}` devuelve el puesto completo con sus competencias:

```json
{
  "id": 1,
  "codigo": "P001",
  "nombrePuesto": "ANALISTA DE RRHH",
  "descripcion": "PUESTO DE ANALISIS DE RRHH",
  "empresa": "CAPITAL HUMANO",
  "competencias": [
    { "idCompetencia": 1, "nombreCompetencia": "TRABAJO EN EQUIPO", "ponderacionRequerida": 5.0 },
    { "idCompetencia": 2, "nombreCompetencia": "COMUNICACION", "ponderacionRequerida": 5.0 }
  ]
}
```

`POST /api/puestos`

```json
{
  "codigo": "P002",
  "nombrePuesto": "DESARROLLADOR",
  "descripcion": "PUESTO DE DESARROLLO",
  "empresa": "ACME",
  "competencias": [
    { "idCompetencia": 1, "ponderacionRequerida": 6.0 },
    { "idCompetencia": 2, "ponderacionRequerida": 4.0 }
  ]
}
```

- `201` si se crea.
- Todos los campos son obligatorios.
- Debe haber al menos una competencia, sin repetir.
- Cada ponderación debe estar entre 0 y 10.
- `409` si el código y/o nombre ya existen, o si la empresa no existe.

`PUT /api/puestos`

Mismo cuerpo que el alta más `"id": 1`. `200` si se modifica. Si el puesto ya tiene cuestionarios generados,
no se pueden agregar ni quitar competencias (`409`).

`DELETE /api/puestos/{id}`: `200` si se da de baja lógica; `409` si tiene evaluaciones asociadas.

### 5.7 Candidatos (CU006)

`GET /api/candidatos?apellido=&nombre=&nroCandidato=`

```json
[
  {
    "nroCandidato": "C-1",
    "apellido": "PEREZ",
    "nombre": "ANA",
    "tipoDocumento": "DNI",
    "nroDocumento": "30111222",
    "fechaNacimiento": "1990-01-01",
    "genero": "M",
    "nacionalidad": "ARGENTINA",
    "email": "ana@test.com"
  }
]
```

Importación desde el navegador:

`POST /api/candidatos/importar-archivo` con `multipart/form-data` y el campo `archivo`.

```bash
curl -X POST localhost:8080/api/candidatos/importar-archivo \
  -H "Authorization: Bearer $TOKEN" \
  -F "archivo=@candidatos.csv"
```

Formato del CSV:

- Separador `;`.
- Codificación UTF-8.
- Encabezado obligatorio con estas columnas:

```text
Nro candidato;Apellido;Nombre;Nro documento;Tipo documento;Fecha de nacimiento;Género;Nacionalidad;Email;Escolaridad;Eliminado
```

- `Tipo documento`: `DNI`, `LE`, `LC` o `PP`.
- `Fecha de nacimiento`: `yyyy-MM-dd`.
- `Género`: `H` o `M`.
- `Eliminado`: `true` o `false`.
- La clave única es `Nro candidato`: si existe se actualiza, si no se crea.
- Si una fila es inválida no se importa ninguna y se devuelven todos los errores.

Respuesta `200`:

```json
{ "candidatosCreados": 1, "candidatosActualizados": 0, "candidatosEliminados": 0 }
```

También existe `POST /api/candidatos/importar` con `{ "rutaArchivo": "/ruta/en/servidor.csv" }` para pruebas
locales/Postman.

## 6. Evaluación de candidatos (CU025)

### 6.1 Validar candidatos

`POST /api/evaluaciones/validar-cuestionarios`

```json
[
  {
    "nroCandidato": "C-1",
    "apellido": "PEREZ",
    "nombre": "ANA",
    "tipoDocumento": "DNI",
    "nroDocumento": "30111222"
  }
]
```

Respuesta `200`: misma lista con `habilitado`:

```json
[
  {
    "nroCandidato": "C-1",
    "apellido": "PEREZ",
    "nombre": "ANA",
    "tipoDocumento": "DNI",
    "nroDocumento": "30111222",
    "habilitado": true
  }
]
```

`habilitado: false` significa que el candidato ya tiene un cuestionario activo o en proceso y no puede ser
evaluado nuevamente.

### 6.2 Generar claves

`POST /api/evaluaciones/claves` con la misma lista de candidatos.

Respuesta `200`:

```json
[
  {
    "nroCandidato": "C-1",
    "apellido": "PEREZ",
    "nombre": "ANA",
    "tipoDocumento": "DNI",
    "nroDocumento": "30111222",
    "claveIngreso": "ABCD1234"
  }
]
```

Las claves son de 8 caracteres alfanuméricos y se generan aleatoriamente.

### 6.3 Datos del puesto para la evaluación

- `GET /api/puestos/{id}/competencias`:

  ```json
  [
    { "idCompetencia": 1, "nombreCompetencia": "TRABAJO EN EQUIPO", "ponderacionRequerida": 5.0 }
  ]
  ```

- `GET /api/puestos/{id}/condiciones-factores`: devuelve los nombres de las competencias que **no** pueden
  evaluarse porque no tienen al menos un factor con 2 preguntas.

  ```json
  ["COMUNICACION"]
  ```

  Si la lista no está vacía, mostrar el aviso y no continuar con la evaluación.

### 6.4 Crear la evaluación

`POST /api/evaluaciones`

```json
{
  "idPuesto": 1,
  "claves": [
    {
      "nroCandidato": "C-1",
      "apellido": "PEREZ",
      "nombre": "ANA",
      "tipoDocumento": "DNI",
      "nroDocumento": "30111222",
      "claveIngreso": "ABCD1234"
    }
  ]
}
```

Respuesta `201`:

```json
{ "idEvaluacion": 1 }
```

Crea un cuestionario en estado `ACTIVO` por cada candidato.

### 6.5 Listar evaluaciones del puesto (para CU028)

`GET /api/evaluaciones?idPuesto=1`

```json
[
  {
    "id": 1,
    "fechaCreacion": "2026-12-12T13:46:59.523945",
    "nombreArchivoExcel": "2026-12-12-13-46-ANALISTA DE RRHH.xls",
    "cantidadCandidatos": 3,
    "cantidadCompletos": 0
  }
]
```

### 6.6 Exportar claves a Excel

`POST /api/evaluaciones/exportar-claves` con el mismo cuerpo que `POST /api/evaluaciones`.

Respuesta: archivo binario `.xls` con `Content-Disposition: attachment; filename="..."`.

En el frontend usar `responseType: 'blob'` y descargar con un objeto `URL`/`<a>`.

## 7. Cuestionario del candidato (CU026)

### 7.1 Obtener el cuestionario activo

`GET /api/cuestionarios/{nroCandidato}/activo` (sin token).

```json
{
  "idCuestionario": 1,
  "nombrePuesto": "ANALISTA DE RRHH",
  "estado": "ACTIVO",
  "cantidadPreguntas": 0,
  "bloqueActual": 0,
  "totalBloques": 0,
  "preguntas": []
}
```

Cuando el cuestionario está en `ACTIVO`, `preguntas` viene vacío: es la pantalla de instrucciones.

### 7.2 Iniciar el cuestionario

`POST /api/cuestionarios/{id}/iniciar` (sin token).

Asigna las preguntas aleatorias, pasa el estado a `EN_PROCESO` y devuelve el primer bloque:

```json
{
  "idCuestionario": 1,
  "nombrePuesto": "ANALISTA DE RRHH",
  "estado": "EN_PROCESO",
  "cantidadPreguntas": 8,
  "bloqueActual": 1,
  "totalBloques": 2,
  "preguntas": [
    {
      "id": 5,
      "nombre": "P1",
      "enunciado": "PREGUNTA 1 DE COMUNICACION 1",
      "descripcion": null,
      "idFactor": 3,
      "idOpcionRespuesta": 1,
      "nombreCompetencia": "COMUNICACION",
      "nombreFactor": "COMUNICACION 1",
      "respuestas": [
        { "id": 1, "orden": 1, "descripcion": "NUNCA", "ponderacion": 1.0 },
        { "id": 2, "orden": 2, "descripcion": "A VECES", "ponderacion": 2.0 },
        { "id": 3, "orden": 3, "descripcion": "CASI SIEMPRE", "ponderacion": 3.0 },
        { "id": 4, "orden": 4, "descripcion": "SIEMPRE", "ponderacion": 4.0 }
      ]
    }
  ]
}
```

Estados posibles: `ACTIVO`, `EN_PROCESO`, `COMPLETO`, `INCOMPLETO`, `SIN_CONTESTAR`.

### 7.3 Guardar las respuestas de un bloque

`PUT /api/cuestionarios/{id}/respuestas` (sin token).

```json
{
  "5": 2,
  "6": 4
}
```

La clave es el `id` de la pregunta y el valor es el `id` del item de respuesta (`preguntas[].respuestas[].id`).

- Devuelve el siguiente bloque o el último con el cuestionario en `COMPLETO`.
- Si falta responder alguna pregunta del bloque: `400` con
  `{"errores":["Pregunta sin responder: P1"]}`.
- Si el cuestionario no está en proceso: `409` con `{"mensaje":"El cuestionario no se encuentra en proceso"}`.
- Si se superó el tiempo o la cantidad de accesos: `409` con el mensaje correspondiente.

## 8. Reportes (CU027 y CU028)

### 8.1 Reporte comparativo (CU027)

`GET /api/evaluaciones/reporte-comparativo?idPuesto=1&nroCandidato=C-1`

```json
{
  "nombrePuesto": "ANALISTA DE RRHH",
  "nombreCandidato": "PEREZ, ANA",
  "competencias": [
    {
      "nombreCompetencia": "TRABAJO EN EQUIPO",
      "ponderacionRequerida": 5.0,
      "puntajeObtenido": 6.0
    }
  ]
}
```

Si el candidato no tiene un cuestionario completo para el puesto: `409` con
`{"mensaje":"El candidato no posee un cuestionario completo para el puesto"}`.

### 8.2 Orden de mérito (CU028)

`POST /api/evaluaciones/orden-merito`

```json
{
  "idPuesto": 1,
  "idsEvaluaciones": [1]
}
```

Si `idsEvaluaciones` es `[]`, se incluyen todas las evaluaciones del puesto.

Respuesta `200`:

```json
{
  "nombrePuesto": "ANALISTA DE RRHH",
  "empresa": "CAPITAL HUMANO",
  "candidatosAprobados": [
    {
      "tipoDocumento": "DNI",
      "nroDocumento": "30111222",
      "apellido": "PEREZ",
      "nombre": "ANA",
      "puntajeObtenido": 6.0,
      "estadoCuestionario": "COMPLETO",
      "fechaInicio": "2026-12-12T14:00:00",
      "fechaFin": "2026-12-12T14:20:00",
      "fechaUltimoIngreso": "2026-12-12T14:20:00",
      "cantidadAccesos": 1
    }
  ],
  "candidatosNoAprobados": [],
  "otrosCandidatos": []
}
```

- `candidatosAprobados`: cuestionarios completos que alcanzaron las ponderaciones mínimas.
- `candidatosNoAprobados`: cuestionarios completos que no las alcanzaron.
- `otrosCandidatos`: cuestionarios no completos (activos, en proceso, incompletos o sin contestar).
- Si el puesto no tiene evaluaciones: `409` con `{"mensaje":"El puesto no posee evaluaciones"}`.

## 9. Mapa de pantallas a endpoints

| Pantalla / CU | Endpoints principales |
| :-- | :-- |
| Login consultor (CU001) | `POST /api/auth/login`, `GET /api/auth/sesion`, `POST /api/auth/logout` |
| Importar candidatos (CU006) | `POST /api/candidatos/importar-archivo`, `GET /api/candidatos` |
| Gestionar puestos (CU008/CU009/CU010/CU011) | `GET /api/puestos`, `GET /api/puestos/{id}`, `POST/PUT/DELETE /api/puestos`, `GET /api/empresas`, `GET /api/competencias` |
| Gestionar competencias (CU012/CU013/CU014/CU015) | `GET/POST/PUT/DELETE /api/competencias` |
| Gestionar factores (CU016/CU017/CU018/CU019) | `GET/POST/PUT/DELETE /api/factores`, `GET /api/competencias` |
| Gestionar opciones (CU024/CU029/CU030/CU031) | `GET/POST/PUT/DELETE /api/opciones-respuesta` |
| Gestionar preguntas (CU020/CU021/CU022/CU023) | `GET/POST/PUT/DELETE /api/preguntas`, `GET /api/factores`, `GET /api/opciones-respuesta` |
| Evaluar candidatos (CU025) | `GET /api/candidatos`, `POST /api/evaluaciones/validar-cuestionarios`, `GET /api/puestos`, `GET /api/puestos/{id}/competencias`, `GET /api/puestos/{id}/condiciones-factores`, `POST /api/evaluaciones/claves`, `POST /api/evaluaciones`, `POST /api/evaluaciones/exportar-claves` |
| Completar cuestionario (CU026) | `POST /api/auth/candidato`, `GET /api/cuestionarios/{nroCandidato}/activo`, `POST /api/cuestionarios/{id}/iniciar`, `PUT /api/cuestionarios/{id}/respuestas` |
| Orden de mérito (CU028) | `GET /api/puestos`, `GET /api/evaluaciones?idPuesto=`, `POST /api/evaluaciones/orden-merito` |
| Reporte comparativo (CU027) | `GET /api/evaluaciones/reporte-comparativo` |

## 10. Flujo completo de prueba

1. `POST /api/auth/login` con `docente` y la contraseña local. Guardar `token`.
2. `GET /api/empresas`: elegir `CAPITAL HUMANO`.
3. `GET /api/competencias`: elegir `TRABAJO EN EQUIPO` y `COMUNICACION`.
4. `GET /api/factores`: verificar que cada competencia tenga factores con 2 preguntas.
5. `GET /api/opciones-respuesta`: elegir `ESCALA DE FRECUENCIA`.
6. `GET /api/puestos`: elegir `ANALISTA DE RRHH`.
7. `GET /api/candidatos`: elegir `C-1`.
8. `POST /api/evaluaciones/validar-cuestionarios` con los candidatos elegidos.
9. `POST /api/evaluaciones/claves` para obtener las claves.
10. `POST /api/evaluaciones` con el puesto y las claves. Guardar `idEvaluacion`.
11. `POST /api/evaluaciones/exportar-claves` para descargar el Excel.
12. `POST /api/auth/candidato` con `DNI`, `30111222` y `CAND0001`.
13. `GET /api/cuestionarios/1/activo` o usar el `idCuestionario` del login.
14. `POST /api/cuestionarios/{id}/iniciar` y responder cada bloque con
    `PUT /api/cuestionarios/{id}/respuestas` hasta que el estado sea `COMPLETO`.
15. `GET /api/evaluaciones?idPuesto=1` para ver los completos.
16. `POST /api/evaluaciones/orden-merito` con `{ "idPuesto": 1, "idsEvaluaciones": [] }`.
17. `GET /api/evaluaciones/reporte-comparativo?idPuesto=1&nroCandidato=C-1`.

## 11. Manejo de errores

| Código | Cuerpo | Cuándo |
| :-- | :-- | :-- |
| 400 | `{"errores":["...","..."]}` | Validaciones de campos, ponderaciones, orden, respuestas incompletas |
| 401 | `{"mensaje":"..."}` o vacío | Login inválido, sesión inexistente o vencida |
| 409 | `{"mensaje":"..."}` | Duplicados, registro en uso, no existe, reglas de estado |

Recomendaciones para el frontend:

- Mostrar todos los mensajes de `errores` juntos, sin tapar el formulario.
- Ante `401`, borrar el token y redirigir al login.
- Ante `409`, mostrar el `mensaje` tal como llega.
- Ante errores de red o `500`, mostrar un mensaje genérico de reintento.

## 12. Limitaciones conocidas

- El backend **no valida roles**: sólo exige sesión para los endpoints de consultor. El frontend debe ocultar
  los menús usando `tipoUsuario`.
- La base es H2 en memoria: los datos se pierden al reiniciar. El perfil dev vuelve a cargar el seed.
- Los `id` son autogenerados; no hardcodearlos.
- CU007 y CU033 no están disponibles.
- La descarga del Excel de claves devuelve un `blob`; no se escribe en el servidor.
