# Guía para probar los cambios

Guía corta para que cualquier integrante levante el proyecto, corra las pruebas y pruebe la API.

## Qué se necesita

- JDK 25 (no hace falta Maven instalado ni una base de datos aparte: se usa H2 en memoria).
- La rama del trabajo (o el PR ya mergeado a `main`).
- Dos archivos: la colección de Postman y el archivo de contraseñas locales.

## Paso a paso (5 minutos)

```bash
# 1. Ubicarse en la rama y actualizar
git switch integration/dao-gestores
git pull

# 2. Contraseñas locales (el archivo NO se versiona)
cp src/main/resources/application-dev.properties.example src/main/resources/application-dev.properties
#    completar app.usuarios-iniciales.docente.contrasenia=...

# 3. Verificar que todo compila y pasa
./mvnw verify          # esperado: 94 tests, BUILD SUCCESS

# 4. Levantar la API
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
#    queda en http://localhost:8080
```

Usuarios iniciales del perfil dev: `sgallardo`, `kkerke`, `fdeibe` (CANDIDATO) y `docente` (CONSULTOR). Un
usuario con contraseña vacía no se crea.

## Probar con Postman

1. Importar los dos JSON de `postman/`:
   - `tp-capitallumano.postman_collection.json`
   - `entorno-local.postman_environment.json`
2. Elegir el entorno **TP Capit@l Humano - local**.
3. Poner la contraseña en la variable `contrasenia`.
4. Ejecutar **CU001 › Login** (guarda el token solo) y después el resto de las carpetas en orden:
   competencia → factor → opción de respuesta → pregunta → evaluación.

## Probar sin Postman

`README.md` tiene la secuencia completa de `curl`, incluido el archivo CSV de CU006.

## Dónde está cada cosa

| Qué | Dónde |
| :-- | :-- |
| Instrucciones completas, endpoints y ejemplos `curl` | `README.md` |
| Colección y entorno de Postman | `postman/` |
| Decisiones y desviaciones | `plan.md` |
| Especificaciones de cada CU | `docs/especificaciones-cu/` |
| Endpoints REST | `src/main/java/com/utn/deso/tp/api/` |
| Lógica de negocio (gestores) | `src/main/java/com/utn/deso/tp/servicios/` |
| Acceso a datos | `src/main/java/com/utn/deso/tp/dao/` y `dao/impl/` |
| DTOs | `src/main/java/com/utn/deso/tp/dto/` |
| Entidades JPA | `src/main/java/com/utn/deso/tp/entidad/` |

## Trampas conocidas

- La base es H2 **en memoria**: al cortar la aplicación se borra todo; los usuarios del perfil dev se recrean en
  cada arranque.
- El token vence a las 8 horas (o al reiniciar la app): volver a ejecutar el Login.
- Los ids de los ejemplos de la colección (`idFactor: 1`, `idOpcionRespuesta: 1`, `idPuesto: 1`) existen sólo si
  se cargaron los datos en orden y con la base recién arrancada.
- El alta de puesto (CU009) exige una empresa existente, y no hay endpoint ni datos iniciales de empresas: en una
  base vacía devuelve 409 `"La empresa indicada no existe"`.

---

# Qué falta antes de empezar el frontend con Next.js

## Bloqueantes (sin esto el frontend no puede cumplir un caso de uso)

1. **CU024 sin búsqueda**: falta `buscarOpcionesDeRespuesta` en `GestorPreguntas` y `GET /api/opciones-respuesta`.
   Sin eso la pantalla de gestión de opciones de respuesta no tiene grilla.
2. **Empresas**: no existe `EmpresaDAO`, ni gestor, ni endpoint, ni datos iniciales. CU009 exige una empresa
   existente, así que hoy no se puede dar de alta un puesto desde el frontend.
3. **CU006 desde el navegador**: el endpoint recibe una ruta del servidor; el navegador sube un archivo, así que
   falta una variante `multipart/form-data` para la importación.
4. **CORS**: falta habilitar `http://localhost:3000`; hoy cualquier request del frontend falla por CORS.
5. **Listado de factores**: falta `GET /api/factores`. Sin eso el alta de pregunta no puede elegir el factor.
6. **Modificar y dar de baja que el menú necesita**: faltan endpoints de CU030 y CU031 (opciones de respuesta),
   CU010 y CU011 (puesto), CU014 y CU015 (competencia) y CU018 y CU019 (factor).
7. **Sesión completa**: el login sólo devuelve el token; falta devolver el tipo de usuario (para ocultar menús de
   CONSULTOR y CANDIDATO) y un endpoint de logout (no existe `cerrarSesion`).
8. **CU032**: `finalizarCuestionariosVencidos` existe pero no se ejecuta nunca (ni endpoint ni tarea programada),
   así que un cuestionario vencido nunca se cierra solo.

## Deseables (no bloquean, pero se van a pedir)

9. **DTOs más ricos**: la evaluación devuelve sólo `idEvaluacion` y el reporte comparativo (CU027) no tiene
   endpoint. Si el frontend muestra esos datos, conviene un DTO.
10. **Datos de ejemplo** (lo pide el enunciado): empresa, competencias, factores, opciones de respuesta, preguntas y
    un puesto de ejemplo, para poder probar sin cargar todo a mano.
11. **Roles por endpoint**: hoy cualquier token válido puede todo; el frontend va a asumir que el backend distingue
    CONSULTOR de CANDIDATO.
12. **Swagger/OpenAPI** (opcional pero valorado) para que el frontend trabaje contra un contrato.

## Lo que NO falta

- DAOs de puestos, competencias, factores, preguntas, opciones de respuesta, candidatos, usuarios, auditoría,
  evaluación y cuestionarios están completos.
- Los DTOs de esos dominios existen.
- Los gestores cubren todos los casos de uso del enunciado salvo la búsqueda de CU024 y el listado de factores.
