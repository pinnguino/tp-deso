### CU012 - Gestión de Competencias
* **Nro:** 012
* **Versión:** 1.1
* **Actores:** Consultor
* **Objetivo:** Este caso de uso permite realizar la Gestión de Competencias, buscando las mismas para modificarlas o eliminarlas o bien creando nuevas competencias.
* **Precondiciones:** Actor autenticado en el sistema.
* **Postcondiciones:**
  * **Éxito:** Los datos de las competencias quedan en el estado deseado.
  * **Fracaso:** La operación no se puede concretar.

#### Flujos
| Flujo Principal | Flujo Alternativo |
| :--- | :--- |
| 1. El actor desea gestionar los datos de las competencias y selecciona del menú la opción Competencias. | |
| 2. El sistema presenta la pantalla en blanco para cargar datos de competencias que sirvan como criterios de búsqueda:<br>• Nombre de competencia | |
| 3. El actor ingresa datos en el campo Nombre y presiona el botón Buscar (si presiona el botón buscar sin ingresar datos en el campo nombre el sistema retorna todas las competencias existentes en la base de datos). | **3.A.** El actor presiona el botón Nuevo.<br>**3.A.1.** El sistema invoca al caso de uso *"CU013 - Dar de alta Competencia"*.<br>**3.A.2** El sistema actualiza la grilla y continúa en el paso 3 del flujo normal. |
| 4. El sistema presenta una lista de las competencias que coinciden con el nombre ingresado. Esta lista contiene el código de la competencia y el nombre. | |
| 5. El actor selecciona una competencia de la lista. | **5.A.** El actor presiona el botón Eliminar.<br>**5.A.1** El sistema invoca al caso de uso *"CU015 - Eliminar Competencia"*.<br>**5.A.2** El sistema actualiza la grilla y continúa en el paso 3 del flujo normal.<br>**5.B.** El actor presiona el botón Modificar.<br>**5.B.1** El sistema invoca al caso de uso *"CU014 - Modificar Competencia"*.<br>**5.B.2** El sistema actualiza la grilla y continúa en el paso 3 del flujo normal. |
| 6. El caso de uso termina. | |

* **Asociaciones de Inclusión:** No posee
* **Asociaciones de Extensión:**
  | CU | Condición |
  | :--- | :--- |
  | `CU013` Dar de alta Competencia | El actor presiona el botón Nuevo. |
  | `CU014` Modificar Competencia | El actor presiona el botón Modificar. |
  | `CU015` Eliminar Competencia | El actor presiona el botón Eliminar. |
* **Requerimientos Especiales:**
  * El criterio de búsqueda es "contiene".
* **Observaciones:**
  * En cualquier flujo del caso de uso el actor puede presionar el botón Salir sin guardar los cambios realizados.
