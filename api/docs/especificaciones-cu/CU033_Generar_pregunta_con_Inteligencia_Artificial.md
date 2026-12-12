### CU033 - Generar pregunta con Inteligencia Artificial
* **Nro:** 033
* **Versión:** 1.0
* **Actores:** Consultor
* **Objetivo:** Crear una nueva pregunta utilizando IA.
* **Precondiciones:**
  * Actor autenticado en el sistema.
  * El Consultor presionó el botón "Generar con IA".
* **Postcondiciones:**
  * **Éxito:** Se crea una nueva pregunta usando IA.
  * **Fracaso:** La operación no se puede concretar.

#### Flujos
| Flujo Principal | Flujo Alternativo |
| :--- | :--- |
| 1. El sistema presenta una ventana emergente con los siguientes datos:<br>• Competencia (Selección),<br>• Factor (Selección),<br>Además presenta un botón "Generar pregunta" y otra "Cancelar". | |
| 2. El actor ingresa TODOS los datos y presiona el botón "Generar pregunta". | **2.A.** El actor NO ingresa TODOS los datos y presiona el botón "Generar pregunta".<br>**2.A.1.** El sistema muestra un mensaje de error detallando TODAS las omisiones en las que se ha incurrido, sin tapar campos ni botones.<br>**2.A.2.** El CU vuelve al paso 2 del flujo principal. |
| 3. Se invoca un servicio externo de IA pasando los parámetros cargados: competencia, factor, descripción y opciones de respuesta. | |
| 4. Se cargan automáticamente (según lo respondido por el servicio) los datos faltantes:<br>• Nombre de Pregunta<br>• Pregunta<br>• Descripción (Opcional)<br>• Opción de Respuesta (Selección) | **4.A** No se puede conectar con el servicio. Se muestra un mensaje emergente *"Ocurrió un error al comunicarse con el servicio de IA. Intente nuevamente más tarde"*. |
| 5. Se vuelve al paso 2 del Flujo Principal del CU 21. | |

* **Asociaciones de Inclusión:** No posee
* **Asociaciones de Extensión:** No Posee
* **Requerimientos Especiales:**
  * La combinación de teclas `<Shift><Tab>` retrocederán un campo.
  * El click y la tecla `<Enter>` tendrán el mismo efecto sobre un botón.
  * No importando el estado de la tecla `<bloqmayús>`, el ingreso de datos literales será SIEMPRE en mayúsculas.
* **Observaciones:**
  * `(1)` La validación de existencia se realiza tanto en lo que respecta al nombre de la pregunta como de la pregunta en cuestión.
  * Las ponderaciones de las opciones de respuesta deben sumar 10 puntos y son siempre 0 o positivas.
  * Cuando se selecciona una Competencia, el sistema carga todos los Factores correspondientes a la Competencia.
