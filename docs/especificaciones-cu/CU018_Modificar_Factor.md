### CU018 - Modificar Factor
* **Nro:** 018
* **Versión:** 1.1
* **Actores:** Consultor
* **Objetivo:** Modificar datos de un factor.
* **Precondiciones:**
  * Actor autenticado en el sistema.
  * El factor ya existe en el sistema.
* **Postcondiciones:**
  * **Éxito:** Los datos de un factor quedan modificados en el sistema.
  * **Fracaso:** Los datos de un factor quedan como estaban en el sistema.

#### Flujos
| Flujo Principal | Flujo Alternativo |
| :--- | :--- |
| 1. El actor desea modificar los datos de un factor. El sistema presenta la pantalla con los datos del factor que se desea modificar.<br>• Código (no editable)<br>• Nombre,<br>• Descripción,<br>• Competencia (selección),<br>• Nro de orden (selección)<br>Además presenta un botón "Aceptar" y otro "Cancelar". | |
| 2. El actor modifica los datos que desea cambiar y presiona el botón "Aceptar". | **2.A.** El actor NO ingresa TODOS los datos y presiona el botón "Aceptar".<br>**2.A.1.** El sistema muestra un mensaje de error detallando TODAS las omisiones en las que se ha incurrido, sin tapar campos ni botones.<br>**2.A.2.** El CU vuelve al paso 2 del flujo principal.<br>**2.B.** El código y/o nombre ya existe.<br>**2.B.1.** El sistema avisa de tal situación.<br>**2.B.2.** El CU vuelve al paso 2 del flujo principal.<br>**2.C.** El nro de orden ya existe para la competencia seleccionada.<br>**2.C.1.** El sistema avisa de tal situación.<br>**2.C.2.** El CU vuelve al paso 2 del flujo principal. |
| 3. El sistema actualiza el factor y presenta un mensaje *"La operación ha culminado con éxito"*. | |
| 4. El CU termina. | |

* **Asociaciones de Inclusión:** No posee
* **Asociaciones de Extensión:** No posee
* **Requerimientos Especiales:**
  * La combinación de teclas `<Shift><Tab>` retrocederán un campo.
  * El click y la tecla `<Enter>` tendrán el mismo efecto sobre un botón.
  * No importando el estado de la tecla `<bloqmayús>`, el ingreso de datos literales será SIEMPRE en mayúsculas.
* **Observaciones:** No posee.
