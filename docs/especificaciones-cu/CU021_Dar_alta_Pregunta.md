### CU021 - Dar alta Pregunta
* **Nro:** 021
* **Versión:** 1.1
* **Actores:** Consultor
* **Objetivo:** Crear una nueva pregunta.
* **Precondiciones:** Actor autenticado en el sistema.
* **Postcondiciones:**
  * **Éxito:** Los datos de la nueva pregunta quedan en el sistema.
  * **Fracaso:** La operación no se puede concretar.

#### Flujos
| Flujo Principal | Flujo Alternativo |
| :--- | :--- |
| 1. El sistema presenta la pantalla de alta de Preguntas con los siguientes datos:<br>• Competencia (Selección),<br>• Factor (Selección),<br>• Nombre de Pregunta<br>• Pregunta,<br>• Descripción (Opcional),<br>• Opción de Respuesta (Selección).<br>Además se presentan 3 (tres) botones: "Generar con IA", "Aceptar" y "Cancelar". | **1.A.1.1** El actor presiona el botón "Generar con IA".<br>**1.A.1.2** Se inicia el CU 33 Generar con IA.<br>**1.A.2.1** El actor presiona el botón "Cancelar".<br>**1.A.2.2** El flujo redirige al CU 020. |
| 2. El actor ingresa TODOS los datos y presiona el botón "Aceptar". | **2.A.** El actor NO ingresa TODOS los datos y presiona el botón "Aceptar".<br>**2.A.1.** El sistema muestra un mensaje de error detallando TODAS las omisiones en las que se ha incurrido, sin tapar campos ni botones.<br>**2.A.3.** El CU vuelve al paso 2 del flujo principal.<br>**2.B.** Alguno de los campos excede su longitud máxima.<br>**2.B.1.** El sistema muestra un mensaje de error detallando TODAS los campos en los que se ha incurrido, sin tapar campos ni botones.<br>**2.B.2.** El CU vuelve al paso 2 del flujo principal.<br>**2.C.** La pregunta ya existe definida para esa competencia y factor (1).<br>**2.C.1.** El sistema avisa de tal situación. Clarificando cuál es la validación no superada.<br>**2.C.2.** El CU vuelve al paso 2 del flujo principal. |
| 3. El sistema registra la nueva pregunta y presenta un mensaje *"La Pregunta Nombre Pregunta se ha creado correctamente ¿Desea cargar otra?"* | |
| 4. El sistema muestra dos botones: "SI" y "NO". | |
| 5. El actor elige "NO". | **5.A.** El actor elige "SI".<br>**5.A.1.** El CU vuelve al paso 1 del flujo principal. |
| 6. El CU termina. | |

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
