### CU013 - Dar de alta Competencia
* **Nro:** 013
* **Versión:** 1.1
* **Actores:** Consultor
* **Objetivo:** Crear una nueva competencia.
* **Precondiciones:** Actor autenticado en el sistema.
* **Postcondiciones:**
  * **Éxito:** Los datos de la nueva competencia quedan en el sistema.
  * **Fracaso:** La operación no se puede concretar.

#### Flujos
| Flujo Principal | Flujo Alternativo |
| :--- | :--- |
| 1. El sistema presenta la pantalla de alta de Competencia con los siguientes datos: Código, Nombre, Descripción. | |
| 2. El actor ingresa TODOS los datos y presiona el botón "Aceptar". | **2.A.** El actor NO ingresa TODOS los datos y presiona el botón "Aceptar".<br>**2.A.1.** El sistema muestra un mensaje de error detallando TODAS las omisiones en las que se ha incurrido, sin tapar campos ni botones.<br>**2.A.3.** El CU vuelve al paso 2 del flujo principal.<br>**2.B.** El código y/o nombre ya existe.<br>**2.B.1.** El sistema avisa de tal situación.<br>**2.B.2.** El CU vuelve al paso 2 del flujo principal. |
| 3. El sistema registra la competencia y presenta un mensaje *"La competencia Nombre Competencia se ha creado correctamente ¿Desea cargar otra?"* | |
| 4. El sistema muestra dos botones: "SI" y "NO". | |
| 5. El actor elige "NO". | **5.A.** El actor elige "SI".<br>**5.A.1.** El CU vuelve al paso 1 del flujo principal. |
| 6. El CU termina. | |

* **Asociaciones de Inclusión:** No posee
* **Asociaciones de Extensión:** No posee
* **Requerimientos Especiales:**
  * La combinación de teclas `<Shift><Tab>` retrocederán un campo.
  * El click y la tecla `<Enter>` tendrán el mismo efecto sobre un botón.
  * No importando el estado de la tecla `<bloqmayús>`, el ingreso de datos literales será SIEMPRE en mayúsculas.
* **Observaciones:** No posee.
