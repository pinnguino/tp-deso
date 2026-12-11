### CU006 - Importar Candidatos
* **Nro:** 006
* **Versión:** 1.1
* **Actores:** Consultor
* **Objetivo:** Este caso de uso permite importar los candidatos desde el sistema de candidatos y CV.
* **Precondiciones:** Actor autenticado en el sistema.
* **Postcondiciones:**
  * **Éxito:** Importación de candidatos realizada con éxito.
  * **Fracaso:** Imposibilidad de importar candidatos.

#### Flujos
| Flujo Principal | Flujo Alternativo |
| :--- | :--- |
| 1. El actor desea importar candidatos desde el sistema de gestión de candidatos y cv. | |
| 2. El sistema presenta una pantalla donde el usuario selecciona en qué carpeta del sistema operativo está el archivo csv a importar. | |
| 3. El actor selecciona el archivo csv a importar y presiona el botón Importar. | |
| 4. El sistema realiza la importación de los candidatos, mostrando luego de la importación un mensaje de éxito con la siguiente estadística:<br>4.1. Cantidad Candidatos creados<br>4.2. Cantidad Candidatos actualizados<br>4.3. Cantidad Candidatos eliminados | |
| 5. El actor presiona el botón aceptar. | |
| 6. El caso de uso finaliza y retorna a la pantalla principal del aplicativo. | |

* **Asociaciones de Inclusión:** No posee
* **Asociaciones de Extensión:** No posee
* **Requerimientos Especiales:**
  * El archivo csv a generar contendrá en la primer fila los nombres de las columnas a importar.
  * El archivo csv contendrá las siguientes columnas, separadas por punto y coma (`;`):
    * `Nro candidato`
    * `Apellido`
    * `Nombre`
    * `Nro documento`
    * `Tipo documento` (DNI, LE, LC, PP)
    * `Fecha de nacimiento` (aaaa-mm-dd)
    * `Género` (H/M)
    * `Nacionalidad`
    * `Email`
    * `Escolaridad`
    * `Eliminado` (True/False)
  * Dado que la importación puede tardar algunos segundos, se solicita se muestre un reloj o barra de estado de avance mientras dura la importación.
* **Observaciones:**
  * En cualquier paso del caso del uso el actor puede cancelar la operación y retornar a la pantalla principal.
  * Cuando se realiza la importación, se consideran como claves única el nro candidato en cada fila.
