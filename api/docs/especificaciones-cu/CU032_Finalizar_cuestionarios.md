### CU032 - Finalizar cuestionarios
* **Nro:** 032
* **Versión:** 1.1
* **Actores:** Sistema
* **Objetivo:** Actualizar la información y dar por finalizados aquellos cuestionarios cuyos plazos definidos para ser completados se han superado.
* **Precondiciones:** Ninguna *(en blanco en documento)*.
* **Postcondiciones:**
  * **Éxito:** Todos los cuestionarios que han superado los plazos para ser completas al momento de la ejecución, pasan al estado correspondiente.
  * **Fracaso:** Imposibilidad de actualizar los cuestionarios.

#### Flujos
| Flujo Principal | Flujo Alternativo |
| :--- | :--- |
| 1. El actor en forma periódica desea actualizar los cuestionarios cuyos plazos para ser completados han vencido. | |
| 2. El sistema recupera aquellos cuestionarios en los cuales se superó el tiempo máximo para completar el cuestionario.<br>El sistema actualizada los cuestionarios al estado "incompleto" y actualiza la hora y fecha del cambio de estado. | |
| 3. El sistema recupera todos los cuestionarios que han superado el tiempo máximo permitido para el estado activo.<br>El sistema coloca los cuestionarios en estado "Sin Contestar" y actualiza la hora y fecha del cambio de estado. | |
| 4. El CU termina. | |

* **Asociaciones de Inclusión:** No posee
* **Asociaciones de Extensión:** No Posee
* **Requerimientos Especiales:**
  * Se debe generar un registro de ejecución del proceso informando fecha y hora y acción (inicio o finalización de la ejecución).
* **Observaciones:** No posee.
