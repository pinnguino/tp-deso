### CU014 - Modificar Competencia
* **Nro:** 014
* **Versión:** 1.1
* **Actores:** Consultor
* **Objetivo:** Modificar datos de una competencia.
* **Precondiciones:**
  * Actor autenticado en el sistema.
  * La competencia ya existe en el sistema.
* **Postcondiciones:**
  * **Éxito:** Los datos de una competencia quedan modificados en el sistema.
  * **Fracaso:** Los datos de una competencia quedan como estaban en el sistema.

#### Flujos
| Flujo Principal | Flujo Alternativo |
| :--- | :--- |
| 1. El actor desea modificar los datos de una competencia. El sistema presenta la pantalla con los datos de la competencia que se desea modificar.<br>• Código (no editable)<br>• Nombre<br>• Descripción<br>Además presenta un botón "Aceptar" y otro "Cancelar". | |
| 2. El actor modifica los datos que desea cambiar y presiona el botón "Aceptar". | **2.A.** El actor blanquea uno o más datos y presiona el botón "Aceptar".<br>**2.A.1.** El sistema muestra un mensaje de error detallando TODAS las omisiones en las que se ha incurrido, sin tapar campos ni botones.<br>**2.A.2.** El CU vuelve al paso 2 del flujo principal.<br>**2.B.** El Nombre ya existe.<br>**2.B.1.** El sistema avisa de tal situación.<br>**2.B.2.** El CU va al paso 2 del flujo principal con foco en el campo Nombre. |
| 3. El sistema actualiza la competencia y presenta un mensaje *"La operación ha culminado con éxito"*. | |
| 4. El CU termina. | |

* **Asociaciones de Inclusión:** No posee
* **Asociaciones de Extensión:** No posee
* **Requerimientos Especiales:**
  * La combinación de teclas `<Shift><Tab>` retrocederán un campo.
  * El click y la tecla `<Enter>` tendrán el mismo efecto sobre un botón.
  * No importando el estado de la tecla `<bloqmayús>`, el ingreso de datos literales será SIEMPRE en mayúsculas.
* **Observaciones:** No posee.
