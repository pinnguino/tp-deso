### CU011 - Dar de baja un Puesto o función
* **Nro:** 011
* **Versión:** 1.1
* **Actores:** Consultor
* **Objetivo:** Eliminar un puesto.
* **Precondiciones:**
  * Actor autenticado en el sistema.
  * El puesto ya existe en el sistema.
* **Postcondiciones:**
  * **Éxito:** Los datos del puesto son eliminados del sistema.
  * **Fracaso:** Los datos del puesto quedan como estaban en el sistema.

#### Flujos
| Flujo Principal | Flujo Alternativo |
| :--- | :--- |
| 1. El actor desea eliminar un puesto del sistema y presiona el botón Eliminar. | |
| 2. El sistema constata que el puesto que se desea eliminar no esté en uso en la base de datos (no tenga evaluaciones asociados): El sistema presenta el mensaje *"Los datos del puesto Nombre Puesto serán eliminados del sistema"* y dos botones: "ELIMINAR" y "CANCELAR". | **2.A.** El sistema constata que el puesto está en uso y presenta el mensaje *"El puesto Nombre Puesto está siendo usado en la base de datos y no puede eliminarse"*.<br>**2.A.1** El actor presiona cualquier tecla.<br>**2.A.2** El CU termina. |
| 3. El actor presiona la tecla "ELIMINAR". El sistema elimina lógicamente el puesto y presenta el cartel: *"Los datos del puesto Nombre Puesto han sido eliminados del sistema."* | **3.A.** El actor presiona la tecla "CANCELAR".<br>**3.A.1.** El CU termina. |
| 4. El actor presiona cualquier tecla. | |
| 5. El CU termina. | |

* **Asociaciones de Inclusión:** No posee
* **Asociaciones de Extensión:** No Posee
* **Requerimientos Especiales:**
  * Se debe generar un registro de auditoría indicando el usuario que eliminó el puesto y fecha y hora de dicha eliminación.
* **Observaciones:** No posee.
