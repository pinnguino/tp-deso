### CU009 - Dar de alta Puesto o función
* **Nro:** 009
* **Versión:** 1.1
* **Actores:** Consultor
* **Objetivo:** Crear un nuevo puesto o función.
* **Precondiciones:** Actor autenticado en el sistema.
* **Postcondiciones:**
  * **Éxito:** Los datos del nuevo puesto quedan en el sistema.
  * **Fracaso:** La operación no se puede concretar.

#### Flujos
| Flujo Principal | Flujo Alternativo |
| :--- | :--- |
| 1. El sistema presenta la pantalla de alta de Puestos con los siguientes datos:<br>• Código,<br>• Nombre del Puesto,<br>• Descripción,<br>• Empresa,<br>• Características del Puesto (conformada por un conjunto de competencias y la ponderación deseada en cada una para este puesto).<br>Además presenta un botón "Aceptar" y otro "Cancelar". | |
| 2. El actor ingresa TODOS los datos y presiona el botón "Aceptar". | **2.A.** El actor NO ingresa TODOS los datos y presiona el botón "Aceptar".<br>**2.A.1.** El sistema muestra un mensaje de error detallando TODAS las omisiones en las que se ha incurrido, sin tapar campos ni botones.<br>**2.A.2.** El CU vuelve al punto 2 del flujo principal.<br>**2.B.** El código Y/O nombre ya existen.<br>**2.B.1.** El sistema avisa de tal situación.<br>**2.B.3.** El CU vuelve al punto 2 del flujo principal. |
| 3. El sistema registra el puesto y presenta un mensaje *"El puesto Nombre Puesto se ha creado correctamente ¿Desea cargar otro?"* | |
| 4. El sistema muestra dos botones: "SI" y "NO". | |
| 5. El actor elige "NO". | **5.A.** El actor elige "SI".<br>**5.A.1.** El CU vuelve al punto 1 del flujo principal. |
| 6. El CU termina. | |

* **Asociaciones de Inclusión:** No posee
* **Asociaciones de Extensión:** No Posee
* **Requerimientos Especiales:**
  * La combinación de teclas `<Shift><Tab>` retrocederán un campo.
  * El click y la tecla `<Enter>` tendrán el mismo efecto sobre un botón.
  * No importando el estado de la tecla `<bloqmayús>`, el ingreso de datos literales será SIEMPRE en mayúsculas.
* **Observaciones:**
  * Cada competencia puede existir una sola vez para cada puesto.
  * Las ponderaciones son valores entre 0 y 10.
