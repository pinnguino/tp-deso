### CU031 - Dar de baja una opción de Respuesta
* **Nro:** 031
* **Versión:** 1.1
* **Actores:** Consultor
* **Objetivo:** Eliminar una opción de respuesta.
* **Precondiciones:**
  * Actor autenticado en el sistema.
  * La opción de respuesta ya existe en el sistema.
* **Postcondiciones:**
  * **Éxito:** Los datos de la opción de respuesta son eliminados del sistema.
  * **Fracaso:** Los datos de la opción de respuesta quedan como estaban en el sistema.

#### Flujos
| Flujo Principal | Flujo Alternativo |
| :--- | :--- |
| 1. El actor desea eliminar una opción de respuesta del sistema y presiona el botón Eliminar. | |
| 2. El sistema constata que la opción de respuesta que se desea eliminar no esté en uso en la base de datos (no tenga preguntas asociadas): El sistema presenta el mensaje *"Los datos de la opción de respuesta Nombre Opción serán eliminados del sistema"* y dos botones: "ELIMINAR" y "CANCELAR". | **2.A.** El sistema constata que la opción de respuesta está en uso en el sistema y presenta el mensaje *"La opción de respuesta Nombre Opción está siendo usada en la base de datos y no puede eliminarse"*.<br>**2.A.1** El actor presiona cualquier tecla.<br>**2.A.2** El CU termina. |
| 3. El actor presiona la tecla "ELIMINAR". El sistema elimina lógicamente la opción de respuesta y presenta el cartel: *"Los datos de la opción de respuesta Nombre Opción han sido eliminados del sistema."* | **3.A.** El actor presiona la tecla "CANCELAR".<br>**3.A.1.** El CU termina. |
| 4. El actor presiona cualquier tecla. | |
| 5. El CU termina. | |

* **Asociaciones de Inclusión:** No posee
* **Asociaciones de Extensión:** No Posee
* **Requerimientos Especiales:**
  * Se debe generar un registro de auditoría indicando el usuario que eliminó la opción de respuesta y fecha y hora de dicha eliminación.
* **Observaciones:** No posee.
