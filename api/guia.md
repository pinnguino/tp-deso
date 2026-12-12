# Guía para probar los cambios

Guía corta para que cualquier integrante levante el proyecto, corra las pruebas y pruebe la API.

## Qué se necesita

- JDK 25 (no hace falta Maven instalado ni una base de datos aparte: se usa H2 en memoria).
- La rama del trabajo (o el PR ya mergeado a `main`).
- Dos archivos: la colección de Postman y el archivo de contraseñas locales.

## Paso a paso (5 minutos)

```bash
# 1. Ubicarse en la rama y actualizar
git switch main
git pull

# 2. Contraseñas locales (el archivo NO se versiona)
cp src/main/resources/application-dev.properties.example src/main/resources/application-dev.properties
#    completar app.usuarios-iniciales.docente.contrasenia=...

# 3. Verificar que todo compila y pasa
./mvnw verify

# 4. Levantar la API
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
#    queda en http://localhost:8080
```

Usuarios iniciales del perfil dev: `sgallardo`, `kkerke`, `fdeibe` (CANDIDATO) y `docente` (CONSULTOR). Un
usuario con contraseña vacía no se crea.

El perfil dev también carga datos de ejemplo: empresas, competencias, factores, una opción de respuesta,
preguntas, un puesto, tres candidatos y una evaluación activa. Las claves de los candidatos son
`CAND0001`, `CAND0002` y `CAND0003`.

## Probar con Postman

1. Importar los dos JSON de `postman/`:
   - `tp-capitallumano.postman_collection.json`
   - `entorno-local.postman_environment.json`
2. Elegir el entorno **TP Capit@l Humano - local**.
3. Poner la contraseña en la variable `contrasenia`.
4. Ejecutar **CU001 › Login** (guarda el token, el usuario y el tipo) y después el resto de las carpetas en
   orden: competencia → factor → opción de respuesta → pregunta → evaluación.

## Probar sin Postman

`README.md` tiene la secuencia completa de `curl`, incluidos el login, la importación multipart y la descarga
del Excel de claves.

## Dónde está cada cosa

| Qué | Dónde |
| :-- | :-- |
| Contrato detallado para el frontend | `docs/contrato-api-frontend.md` |
| Instrucciones completas, endpoints y ejemplos `curl` | `README.md` |
| Colección y entorno de Postman | `postman/` |
| Decisiones y desviaciones | `plan.md` |
| Especificaciones de cada CU | `docs/especificaciones-cu/` |
| Endpoints REST | `src/main/java/com/utn/deso/tp/api/` |
| Lógica de negocio (gestores) | `src/main/java/com/utn/deso/tp/servicios/` |
| Acceso a datos | `src/main/java/com/utn/deso/tp/dao/` y `dao/impl/` |
| DTOs | `src/main/java/com/utn/deso/tp/dto/` |
| Entidades JPA | `src/main/java/com/utn/deso/tp/entidad/` |
| Scripts de esquema y datos | `src/main/resources/db/` |

## Estado para el frontend

La API está lista para construir el frontend de Next.js. Incluye:

- Login con token, consulta de sesión y logout.
- CRUD de empresas, competencias, factores, opciones de respuesta, preguntas y puestos.
- Importación de candidatos por archivo (multipart) y por ruta del servidor.
- Evaluación de candidatos, generación de claves, evaluación, exportación Excel, reporte comparativo y orden
  de mérito.
- Cuestionario del candidato por bloques.
- CORS habilitado para `http://localhost:3000`.
- Datos de ejemplo y claves fijas para probar sin cargar todo a mano.

## Trampas conocidas

- La base es H2 **en memoria**: al cortar la aplicación se borra todo; los datos del perfil dev se recrean en
  cada arranque.
- El token vence a las 8 horas (o al reiniciar la app): volver a ejecutar el Login.
- Los ids de los ejemplos (`idFactor`, `idOpcionRespuesta`, `idPuesto`) son generados por la base. En una base
  con el seed del perfil dev los ids son estables, pero el frontend debe descubrirlos con los GET.
- Las bajas ya no reciben `?usuario=`: el usuario se toma de la sesión.
- El alta de puesto (CU009) exige una empresa existente; el perfil dev ya carga `CAPITAL HUMANO` y `ACME`, y
  existe `GET/POST /api/empresas` para gestionarlas.
