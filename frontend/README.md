# Frontend — Capit@l Humano

Aplicación Next.js 15 (App Router, React 19, TypeScript) que consume la API REST de Spring Boot del repositorio
(`../api`). Reemplaza los datos de demostración del prototipo por llamadas reales a los endpoints documentados en
`../api/docs/contrato-api-frontend.md`.

## Requisitos

- Node.js 20 o superior (probado con Node 22) y npm.
- La API de Spring Boot corriendo en `http://localhost:8080` (ver `../README.md`, sección "Levantar la API").
- El perfil `dev` crea los datos de prueba y los usuarios iniciales.

## Instalación

```bash
npm install
```

## Variables de entorno

1. Copiar el archivo de ejemplo:

   ```bash
   cp .env.example .env.local
   ```

2. Ajustar la URL base si la API no corre en el puerto 8080:

   ```env
   NEXT_PUBLIC_API_BASE_URL=http://localhost:8080/api
   ```

   Si la variable no está definida, el cliente usa `http://localhost:8080/api` como valor por defecto
   (`lib/api/client.ts`). `.env.local` no se versiona.

## Ejecución

```bash
npm run dev      # http://localhost:3000
npm run build    # build de producción
npm run start    # sirve el build
npm run typecheck
npm run lint     # tsc --noEmit + eslint
```

La API habilita CORS para `http://localhost:3000` y `http://127.0.0.1:3000`.

## Credenciales

### Consultor (CU001)

Usuario `docente`, tipo `CONSULTOR`. La contraseña se define en `api/src/main/resources/application-dev.properties`
(archivo local, no versionado). En el entorno de desarrollo de este TP se cargó:

| Usuario | Contraseña |
| :-- | :-- |
| `docente` | `capital2026` |

Si el archivo no existe, copiar `application-dev.properties.example`, completar
`app.usuarios-iniciales.docente.contrasenia` y reiniciar la API: el usuario se crea al arrancar.

### Candidato (CU001, paso 3.A)

El candidato no recibe token: ingresa tipo y número de documento más la clave de ingreso de su cuestionario.
El seed del perfil `dev` crea tres candidatos con claves fijas:

| Tipo y N° documento | Clave | Candidato |
| :-- | :-- | :-- |
| `DNI 30111222` | `CAND0001` | `C-1` PEREZ, ANA |
| `DNI 30222333` | `CAND0002` | `C-2` GOMEZ, LUIS |
| `DNI 30333444` | `CAND0003` | `C-3` DIAZ, MARIA |

Las claves que se generan al crear una evaluación nueva (CU025) salen en pantalla y en el Excel exportado; las del
cuadro son las del seed.

## Casos de uso integrados

| CU | Pantalla | Estado |
| :-- | :-- | :-- |
| CU001 | Login del consultor y acceso del candidato | Integrado (`/auth/**`) |
| CU006 | Importar candidatos (CSV, multipart) | Integrado |
| CU008, CU009, CU010 | Puestos: búsqueda, alta, modificación | Integrado |
| CU012, CU013 | Competencias: listado y alta | Integrado |
| CU016, CU017 | Factores: listado y alta | Integrado |
| CU020, CU021, CU022, CU023 | Preguntas: búsqueda, alta, modificación, baja | Integrado |
| CU024, CU029, CU030, CU031 | Opciones de respuesta: listado, alta, modificación, baja | Integrado |
| CU025 | Evaluar candidatos (asistente de 3 pasos + claves + Excel) | Integrado |
| CU026 | Portal del candidato (instrucciones, bloques, éxito) | Integrado |
| CU027 | Reporte comparativo | Integrado |
| CU028 | Orden de mérito | Integrado |

- **CU011, CU014, CU015, CU018, CU019**: los endpoints de baja existen en la API, pero el prototipo no tiene botón de
  baja para puestos, competencias y factores; el frontend no los invoca.
- **CU033** (generar pregunta con IA): no hay endpoint. El botón "Generar con IA" muestra una sugerencia armada en
  el cliente y lo advierte en pantalla; no se presenta como funcionalidad del backend.
- **CU007** (exportar resultados): no está expuesto por la API. La exportación CSV del orden de mérito se arma en el
  navegador con los datos del reporte.

## Estructura de la integración

```text
lib/
├── api/
│   ├── client.ts      <- fetch centralizado: URL base, token Bearer, errores, blobs, multipart
│   ├── dto.ts         <- tipos de los DTO reales de la API
│   ├── adapters.ts    <- DTO -> modelos de la interfaz (ids string, nombres de competencia)
│   └── endpoints.ts   <- una función por endpoint, agrupadas por caso de uso
└── types.ts           <- modelos que consumen los componentes
```

Reglas que respeta el código:

- Ningún componente arma URLs ni interpreta DTOs: sólo llama a `lib/api/endpoints.ts`.
- la sesión del consultor se guarda en `localStorage` (sólo el token y los datos de usuario); ante un 401 se limpia
  y se vuelve al login.
- Los mensajes de error se muestran tal como los devuelve la API (`{mensaje}` o `{errores[]}`).
- No hay reglas de negocio duplicadas: validaciones de ponderaciones, duplicados, estados de cuestionario, cálculo de
  puntajes y orden de mérito los resuelve el backend.

## Endpoints utilizados

| CU | Endpoint |
| :-- | :-- |
| 001 | `POST /api/auth/login`, `GET /api/auth/sesion`, `POST /api/auth/logout`, `POST /api/auth/candidato` |
| 006 | `GET /api/candidatos`, `POST /api/candidatos/importar-archivo` |
| 008/009/010 | `GET /api/puestos`, `GET /api/puestos/{id}`, `POST /api/puestos`, `PUT /api/puestos` |
| 012/013 | `GET /api/competencias`, `POST /api/competencias` |
| 016/017 | `GET /api/factores`, `POST /api/factores` |
| 020/021/022/023 | `GET /api/preguntas`, `POST /api/preguntas`, `PUT /api/preguntas`, `DELETE /api/preguntas/{id}` |
| 024/029/030/031 | `GET /api/opciones-respuesta`, `POST /api/opciones-respuesta`, `PUT /api/opciones-respuesta`, `DELETE /api/opciones-respuesta/{id}` |
| 025 | `POST /api/evaluaciones/validar-cuestionarios`, `GET /api/puestos/{id}/condiciones-factores`, `POST /api/evaluaciones/claves`, `POST /api/evaluaciones`, `POST /api/evaluaciones/exportar-claves` |
| 026 | `POST /api/auth/candidato`, `POST /api/cuestionarios/{id}/iniciar`, `PUT /api/cuestionarios/{id}/respuestas` |
| 027 | `GET /api/evaluaciones/reporte-comparativo` |
| 028 | `GET /api/evaluaciones?idPuesto=`, `POST /api/evaluaciones/orden-merito` |
| Soporte | `GET /api/empresas`, `POST /api/empresas` |

## Limitaciones conocidas (lado backend)

1. `POST /api/auth/candidato` devuelve sólo el cuestionario (`CuestionarioDTO`): no incluye el nombre del candidato,
   así que el portal lo identifica con el tipo y número de documento que ingresó. Agregar `apellido`/`nombre` a la
   respuesta es el cambio mínimo pendiente si se quiere saludar por nombre.
2. `CandidatoDTO` no expone `escolaridad` ni `eliminado`; la columna "Escolaridad" no se muestra en el frontend.
3. El orden de mérito devuelve `CandidatoMeritoDTO` sin `nroCandidato` ni `idEvaluacion`; la tabla se arma con
   documento, apellido, nombre, puntaje, estado, fechas y accesos.
4. No hay endpoint para "candidatos de una evaluación": el asistente de CU025 parte de la búsqueda de candidatos
   (`GET /api/candidatos`), que es lo que describe el flujo.
5. `GET /api/candidatos` incluye candidatos con baja lógica, salvo que se aplique el filtro `eliminado = false` en
   `CandidatosDAOImpl.buscarCandidatos` (ajuste preparado en el backend de este repositorio).
