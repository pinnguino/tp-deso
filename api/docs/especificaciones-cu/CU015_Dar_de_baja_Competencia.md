### CU015 - Dar de baja Competencia
* **Nro:** 015
* **Versión:** 1.1
* **Actores:** Consultor
* **Objetivo:** Eliminar una competencia.
* **Precondiciones:**
  * Actor autenticado en el sistema.
  * La competencia ya existe en el sistema.
* **Postcondiciones:**
  * **Éxito:** Los datos de la competencia son eliminados del sistema.
  * **Fracaso:** Los datos de la competencia quedan como estaban en el sistema.

#### Flujos
| Flujo Principal | Flujo Alternativo |
| :--- | :--- |
| 1. El actor desea eliminar una competencia del sistema y presiona el botón Eliminar. | |
| 2. El sistema constata que la competencia que desea eliminar no esté en uso en la base de datos (no tenga factores asociados y no esté asociada a una función o puesto): El sistema presenta el mensaje *"Los datos de la competencia Nombre Competencia serán eliminados del sistema"* y dos botones: "ELIMINAR" y "CANCELAR". | **2.A.** El sistema constata que la competencia está en uso en el sistema y presenta el mensaje *"La competencia Nombre Competencia está siendo usada en la base de datos y no puede eliminarse"*.<br>**2.A.1** El actor presiona cualquier tecla.<br>**2.A.2** El CU termina. |
| 3. El actor presiona el botón "ELIMINAR". El sistema elimina lógicamente la competencia y presenta el cartel: *"Los datos de la competencia Nombre Competencia han sido eliminados del sistema."* | **3.A.** El actor presiona la tecla "CANCELAR".<br>**3.A.1.** El CU termina. |
| 4. El actor presiona cualquier tecla. | |
| 5. El CU termina. | |

* **Asociaciones de Inclusión:** No posee
* **Asociaciones de Extensión:** No posee
* **Requerimientos Especiales:**
  * Se debe generar un registro de auditoría indicando el usuario que eliminó la competencia y fecha y hora de dicha eliminación.
* **Observaciones:** No posee.
