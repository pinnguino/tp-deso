### CU029 - Dar de alta Opción de Respuesta
* **Nro:** 029
* **Versión:** 1.1
* **Actores:** Consultor
* **Objetivo:** Crear una nueva opción de respuesta.
* **Precondiciones:** Actor autenticado en el sistema.
* **Postcondiciones:**
  * **Éxito:** Los datos de la nueva opción de respuesta quedan en el sistema.
  * **Fracaso:** La operación no se puede concretar.

#### Flujos
| Flujo Principal | Flujo Alternativo |
| :--- | :--- |
| 1. El sistema presenta la pantalla de alta de Opción de Respuesta con los siguientes datos:<br>• Nombre,<br>• Descripción,<br>• Lista de Opciones (orden de visualización, descripción).<br>Además presenta un botón "Aceptar" y otro "Cancelar". | |
| 2. El actor ingresa TODOS los datos y presiona el botón "Aceptar". | **2.A.** El actor NO ingresa TODOS los datos y presiona el botón "Aceptar".<br>**2.A.1.** El sistema muestra un mensaje de error detallando TODAS las omisiones en las que se ha incurrido, sin tapar campos ni botones.<br>**2.A.2.** El CU vuelve al punto 2 del flujo principal.<br>**2.B.** El nombre ya existe.<br>**2.B.1.** El sistema avisa de tal situación.<br>**2.B.2.** El CU vuelve al paso 2 del flujo principal.<br>**2.C.** El Orden de visualización no es consecutivo.<br>**2.C.1.** El sistema avisa de tal situación.<br>**2.C.2.** El CU vuelve al paso 2 del flujo principal.<br>**2.D.** La descripción de opción esta más de una vez en la Opción de Respuesta.<br>**2.D.1.** El sistema avisa de tal situación.<br>**2.D.2.** El CU vuelve al punto 2 del flujo principal. |
| 3. El sistema registra la opción de respuesta y presenta un mensaje *"La opción Nombre se ha creado correctamente ¿Desea cargar otra?"* | |
| 4. El sistema muestra dos botones: "SI" y "NO". | |
| 5. El actor elige "NO". | **5.A.** El actor elige "SI".<br>**5.A.1.** El CU vuelve al punto 1 del flujo principal. |
| 6. El CU termina. | |

* **Asociaciones de Inclusión:** No posee
* **Asociaciones de Extensión:** No Posee
* **Requerimientos Especiales:**
  * La combinación de teclas `<Shift><Tab>` retrocederán un campo.
  * El click y la tecla `<Enter>` tendrán el mismo efecto sobre un botón.
  * No importando el estado de la tecla `<bloqmayús>`, el ingreso de datos literales será SIEMPRE en mayúsculas.
* **Observaciones:** No posee.
