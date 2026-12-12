### CU007 - Exportar Resultados
* **Nro:** 007
* **Versión:** 1.1
* **Actores:** Consultor
* **Objetivo:** Generar un archivo csv con los resultados obtenidos por los candidatos.
* **Precondiciones:** Actor autenticado en el sistema.
* **Postcondiciones:**
  * **Éxito:** Archivo de texto generado.
  * **Fracaso:** Imposibilidad de generar el archivo de texto.

#### Flujos
| Flujo Principal | Flujo Alternativo |
| :--- | :--- |
| 1. El actor desea exportar los resultados obtenidos por los candidatos evaluados en una función o puesto. | |
| 2. El sistema presenta la pantalla de Búsqueda de Funciones con los siguientes filtros: Nombre de Función o puesto, Empresa, Fecha de finalización de cuestionario (desde/hasta). | |
| 3. El actor completa el/los filtros (al menos uno) y el sistema completa la grilla con las funciones que cumplan con los criterios de búsqueda. | |
| 4. El actor selecciona una función o puesto. | |
| 5. El sistema presenta la lista de candidatos que han sido evaluados en la función seleccionada. Se muestra apellido, nombre, tipo documento, nro documento, nro candidato, fecha de finalización del cuestionario. | |
| 6. El actor selecciona la opción "Exportar". | **6.A.** El actor presiona el botón exportar sin haber seleccionado una función.<br>**6.A.1.** El sistema presenta un mensaje indicando que se debe seleccionar una función.<br>**6.A.2.** El sistema retorna al paso 5 del flujo principal. |
| 7. El sistema presenta una pantalla donde el usuario selecciona en qué carpeta del sistema operativo desea guardar el archivo csv. | |
| 8. El actor selecciona la carpeta y presiona el botón Guardar. | |
| 9. El sistema guarda el archivo. | |
| 10. El caso de uso finaliza y retorna a la pantalla principal del aplicativo. | |

* **Asociaciones de Inclusión:** No posee
* **Asociaciones de Extensión:** No posee
* **Requerimientos Especiales:**
  * El archivo csv a generar contendrá en la primer fila los nombres de las columnas a exportar.
  * El archivo csv contendrá las siguientes columnas, separadas por punto y coma (`;`):
    * `Nro candidato`
    * `Apellido`
    * `Nombre`
    * `Tipo documento`
    * `Nro documento`
    * `Código Competencia`
    * `Resultado`
    * `Nombre puesto`
    * `Código puesto`
    * `Fecha finalización cuestionario`
* **Observaciones:**
  * Se considera que un candidato ha sido evaluado en una función cuando el estado del cuestionario es "Completo".
  * En cualquier paso del caso de uso el actor puede cancelar la operación y retornar a la pantalla principal.
  * El nombre del archivo csv a exportar se conformará de la siguiente manera: `aaaa-mm-dd-hh-mm-Empresa-NombreFunción.csv`.
