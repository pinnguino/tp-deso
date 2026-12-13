### CU023 - Dar de baja una Pregunta
* **Nro:** 023
* **Versión:** 1.1
* **Actores:** Consultor
* **Objetivo:** Eliminar una pregunta.
* **Precondiciones:**
  * Actor autenticado en el sistema.
  * La pregunta ya existe en el sistema.
* **Postcondiciones:**
  * **Éxito:** Los datos de la pregunta son eliminados del sistema.
  * **Fracaso:** Los datos de la pregunta quedan como estaban en el sistema.

#### Flujos
| Flujo Principal | Flujo Alternativo |
| :--- | :--- |
| 1. El actor desea eliminar una pregunta del sistema y presiona el botón Eliminar. | |
| 2. El sistema presenta el mensaje *"Los datos de la pregunta Nombre Pregunta serán eliminados del sistema"* y dos botones: "ELIMINAR" y "CANCELAR". | |
| 3. El actor presiona el botón "ELIMINAR". El sistema elimina lógicamente la pregunta y presenta el cartel: *"Los datos de la pregunta Nombre Pregunta han sido eliminados del sistema."* | **3.A.** El actor presiona la tecla "CANCELAR".<br>**3.A.1.** El CU termina. |
| 4. El actor presiona cualquier tecla. | |
| 5. El CU termina. | |

* **Asociaciones de Inclusión:** No posee
* **Asociaciones de Extensión:** No Posee
* **Requerimientos Especiales:**
  * Se debe generar un registro de auditoría indicando el usuario que eliminó la pregunta y fecha y hora de dicha eliminación.
* **Observaciones:** No posee.
