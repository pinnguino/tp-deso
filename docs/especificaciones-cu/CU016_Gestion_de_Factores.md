### CU016 - Gestión de Factores
* **Nro:** 016
* **Versión:** 1.1
* **Actores:** Consultor
* **Objetivo:** Este caso de uso permite realizar la Gestión de Factores, buscando los mismos para modificarlos o eliminarlos o bien creando nuevos factores.
* **Precondiciones:**
  * Actor autenticado en el sistema.
  * Competencias existentes en el sistema.
* **Postcondiciones:**
  * **Éxito:** Los datos de los factores quedan en el estado deseado.
  * **Fracaso:** La operación no se puede concretar.

#### Flujos
| Flujo Principal | Flujo Alternativo |
| :--- | :--- |
| 1. El actor desea gestionar los datos de los factores y selecciona del menú la opción Factores. | |
| 2. El sistema presenta la pantalla en blanco para cargar datos de factores que sirvan como criterios de búsqueda:<br>• Nombre de competencia<br>• Nombre de factor | |
| 3. El actor ingresa datos en el/los campos de filtrado y presiona el botón Buscar. | **3.A.** El actor presiona el botón Nuevo.<br>**3.A.1.** El sistema invoca al caso de uso *"CU017 - Dar de alta Factor"*.<br>**3.A.2** El sistema actualiza la grilla y continúa en el paso 3 del flujo normal. |
| 4. El sistema presenta una lista de los factores que coinciden con los valores ingresados en los filtros. Esta lista contiene el código de factor, nombre de factor y competencia. La lista se muestra ordenada por nombre de factor. | |
| 5. El actor selecciona un factor de la lista. | **5.A.** El actor presiona el botón Eliminar.<br>**5.A.1** El sistema invoca al caso de uso *"CU019 - Eliminar Factor"*.<br>**5.A.2** El sistema actualiza la grilla y continúa en el paso 3 del flujo normal.<br>**5.B.** El actor presiona el botón Modificar.<br>**5.B.1** El sistema invoca al caso de uso *"CU018 - Modificar Factor"*.<br>**5.B.2** El sistema actualiza la grilla y continúa en el paso 3 del flujo normal. |
| 6. El caso de uso termina. | |

* **Asociaciones de Inclusión:** No posee
* **Asociaciones de Extensión:**
  | CU | Condición |
  | :--- | :--- |
  | `CU017` Dar de alta Factor | El actor presiona el botón Nuevo. |
  | `CU018` Modificar Factor | El actor presiona el botón Modificar. |
  | `CU019` Eliminar Factor | El actor presiona el botón Eliminar. |
* **Requerimientos Especiales:**
  * El criterio de búsqueda es "contiene".
* **Observaciones:**
  * En cualquier flujo del caso de uso el actor puede presionar el botón Salir sin guardar los cambios realizados.
