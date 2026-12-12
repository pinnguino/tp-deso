### CU022 - Modificar Pregunta
* **Nro:** 022
* **Versión:** 1.1
* **Actores:** Consultor
* **Objetivo:** Modificar datos de una pregunta.
* **Precondiciones:**
  * Actor autenticado en el sistema.
  * La pregunta ya existe en el sistema.
* **Postcondiciones:**
  * **Éxito:** Los datos de una pregunta quedan modificados en el sistema.
  * **Fracaso:** Los datos de una pregunta quedan como estaban en el sistema.

#### Flujos
| Flujo Principal | Flujo Alternativo |
| :--- | :--- |
| 1. El actor desea modificar los datos de una pregunta. El sistema presenta la pantalla con los datos de la pregunta que se desea modificar.<br>• Competencia (Sólo Lectura),<br>• Factor (Sólo Lectura),<br>• Nombre de Pregunta<br>• Pregunta,<br>• Descripción (Opcional),<br>• Opción de Respuesta (Selección).<br>Además presenta un botón "Aceptar" y otro "Cancelar". | |
| 2. El actor modifica los datos que desea cambiar y presiona el botón "Aceptar". | **2.A.** El actor blanquea uno o más datos y presiona el botón "Aceptar".<br>**2.A.1.** El sistema muestra un mensaje de error detallando TODAS las omisiones en las que se ha incurrido, sin tapar campos ni botones.<br>**2.A.2.** El CU vuelve al punto 2 del flujo principal.<br>**2.B.** Alguno de los campos excede su longitud máxima.<br>**2.B.1.** El sistema muestra un mensaje de error detallando TODAS los campos en los que se ha incurrido, sin tapar campos ni botones.<br>**2.B.2.** El CU vuelve al punto 2 del flujo principal.<br>**2.C.** La pregunta ya existe definida para esa competencia y factor (1).<br>**2.C.1.** El sistema avisa de tal situación. Clarificando cuál es la validación no superada.<br>**2.C.2.** El CU va al punto 2 del flujo principal con foco en el campo Nombre. |
| 3. El sistema actualiza la pregunta y presenta un mensaje *"La operación ha culminado con éxito"*. | |
| 4. El CU termina. | |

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
  * Al momento de seleccionar la Opción de Respuesta, se deberá mostrar la grilla de Opciones 3 columnas: Orden (solo lectura), Descripción (Sólo lectura) y Ponderación (editable) ordenada por orden.
