### CU017 - Dar de alta Factor
* **Nro:** 017
* **Versión:** 1.1
* **Actores:** Consultor
* **Objetivo:** Crear un nuevo factor.
* **Precondiciones:**
  * Actor autenticado en el sistema.
  * Al menos una competencia creada en el sistema.
* **Postcondiciones:**
  * **Éxito:** Los datos del nuevo factor quedan en el sistema.
  * **Fracaso:** La operación no se puede concretar.

#### Flujos
| Flujo Principal | Flujo Alternativo |
| :--- | :--- |
| 1. El sistema presenta la pantalla de alta de Factor con los siguientes datos: Código, Nombre, Descripción, Competencia (selección), Nro de orden (selección). | |
| 2. El actor ingresa TODOS los datos y presiona el botón "Aceptar". | **2.A.** El actor NO ingresa TODOS los datos y presiona el botón "Aceptar".<br>**2.A.1.** El sistema muestra un mensaje de error detallando TODAS las omisiones en las que se ha incurrido, sin tapar campos ni botones.<br>**2.A.2.** El CU vuelve al paso 2 del flujo principal.<br>**2.B.** El código y/o nombre ya existe.<br>**2.B.1.** El sistema avisa de tal situación.<br>**2.B.2.** El CU vuelve al paso 2 del flujo principal.<br>**2.C.** El nro de orden ya existe para la competencia seleccionada.<br>**2.C.1.** El sistema avisa de tal situación.<br>**2.C.2.** El CU vuelve al paso 2 del flujo principal. |
| 3. El sistema registra el factor y presenta un mensaje *"El factor Nombre_Factor se ha creado correctamente ¿Desea cargar otro?"* | |
| 4. El sistema muestra dos botones: "SI" y "NO". | |
| 5. El actor elige "NO". | **5.A.** El actor elige "SI".<br>**5.A.1.** El CU vuelve al paso 1 del flujo principal. |
| 6. El CU termina. | |

* **Asociaciones de Inclusión:** No posee
* **Asociaciones de Extensión:** No posee
* **Requerimientos Especiales:**
  * La combinación de teclas `<Shift><Tab>` retrocederán un campo.
  * El click y la tecla `<Enter>` tendrán el mismo efecto sobre un botón.
  * No importando el estado de la tecla `<bloqmayús>`, el ingreso de datos literales será SIEMPRE en mayúsculas.
  * Se debe contemplar un mecanismo que facilite gestionar el orden del factor dentro de la competencia.
* **Observaciones:** No posee.
