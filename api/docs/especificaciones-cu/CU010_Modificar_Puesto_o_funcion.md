### CU010 - Modificar Puesto o función
* **Nro:** 010
* **Versión:** 1.1
* **Actores:** Consultor
* **Objetivo:** Modificar datos de un puesto.
* **Precondiciones:**
  * Actor autenticado en el sistema.
  * El puesto ya existe en el sistema.
* **Postcondiciones:**
  * **Éxito:** Los datos de un puesto quedan modificados en el sistema.
  * **Fracaso:** Los datos de un puesto quedan como estaban en el sistema.

#### Flujos
| Flujo Principal | Flujo Alternativo |
| :--- | :--- |
| 1. El actor desea modificar los datos de un puesto. El sistema presenta la pantalla con los datos del puesto que se desea modificar.<br>• Código (no editable)<br>• Nombre del Puesto,<br>• Descripción,<br>• Empresa,<br>• Características del Puesto<br>Además presenta un botón "Aceptar" y otro "Cancelar". | |
| 2. El actor modifica los datos que desea cambiar y presiona el botón "Aceptar". | **2.A.** El actor blanquea uno o más datos y presiona el botón "Aceptar".<br>**2.A.1.** El sistema muestra un mensaje de error detallando TODAS las omisiones en las que se ha incurrido, sin tapar campos ni botones.<br>**2.A.2.** El CU vuelve al punto 2 del flujo principal.<br>**2.B.** El Nombre ya existe.<br>**2.B.1.** El sistema avisa de tal situación.<br>**2.B.2.** El CU va al punto 2 del flujo principal con foco en el campo Nombre.<br>**2.C.** Se desean agregar/quitar funciones al puesto y ya existen cuestionarios generados para el mismo.<br>**2.C.1.** El sistema avisa de tal situación.<br>**2.C.2.** El CU va al punto 2 del flujo principal con foco en el campo Nombre. |
| 3. El sistema actualiza el puesto y presenta el mensaje *"La operación ha culminado con éxito"*. | |
| 4. El CU termina. | |

* **Asociaciones de Inclusión:** No posee
* **Asociaciones de Extensión:** No Posee
* **Requerimientos Especiales:**
  * La combinación de teclas `<Shift><Tab>` retrocederán un campo.
  * El click y la tecla `<Enter>` tendrán el mismo efecto sobre un botón.
  * No importando el estado de la tecla `<bloqmayús>`, el ingreso de datos literales será SIEMPRE en mayúsculas.
* **Observaciones:**
  * Cada competencia puede existir una sola vez para cada puesto.
  * Las ponderaciones son valores entre 0 y 10.
