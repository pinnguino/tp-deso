### CU026 - Completar Cuestionario
* **Nro:** 026
* **Versión:** 1.1
* **Actores:** Candidato
* **Objetivo:** Realizar o completar el cuestionario creado para un candidato en un puesto dado.
* **Precondiciones:**
  * Actor autenticado en el sistema.
  * Cuestionario existente para el candidato en estado activo o en proceso.
  * No se haya superado la cantidad máxima de accesos permitidos al usuario. Si es así el sistema deberá presentar un mensaje indicando la situación, colocar al cuestionario en estado "incompleto".
* **Postcondiciones:**
  * **Éxito:** El cuestionario ha sido respondido.
  * **Fracaso:** Imposibilidad de concluir la realización del cuestionario.

#### Flujos
| Flujo Principal | Flujo Alternativo |
| :--- | :--- |
| 1. El cuestionario se encuentra en el estado activo. El sistema presenta la pantalla "Cuestionario Instrucciones". Además presenta un botón "Aceptar" y otra "Cancelar". | **1.A** El usuario superó el tiempo máximo para completar el cuestionario (2).<br>**1.A.1** El sistema coloca al cuestionario en estado "incompleto" y actualiza la hora y fecha en que fue puesto como incompleto.<br>**1.A.2.** El sistema avisa de tal situación.<br>**1.A.3.** El CU finaliza.<br>**1.B** El cuestionario superó el tiempo máximo permitido para el estado activo.<br>**1.B.1** *(en doc: 1.A.1)* El sistema coloca al cuestionario en estado "Sin Contestar" y actualiza la hora y fecha en que fue puesto en ese estado.<br>**1.B.2.** *(en doc: 1.A.2)* El sistema avisa de tal situación.<br>**1.B.3.** *(en doc: 1.A.3)* El CU finaliza.<br>**1.C** El actor ya había ingresado a completar el cuestionario previamente.<br>**1.C.1** *(en doc: 1.A.1)* El sistema recupera de la base de datos el cuestionario que está en proceso de llenado por parte del usuario y se posiciona en el bloque que aún no ha sido respondido.<br>**1.C.2** *(en doc: 1.A.2)* El CU continúa por el paso 5. |
| 2. El actor lee las instrucciones y presiona el botón Aceptar. | **2.A** El actor presiona el botón Cancelar.<br>**2.A.1.** El CU termina. |
| 3. El sistema recupera el cuestionario y recupera las competencias que serán evaluadas. Por cada competencia recupera los factores asociados a las mismas y por cada factor (que disponga de al menos 2 preguntas), recupera las preguntas, con sus respectivas opciones de respuestas.<br>El sistema asocia al cuestionario las preguntas (elegidas al azar) que serán utilizadas en el mismo (1).<br>El sistema guarda el cuestionario que completará el usuario en la base de datos a fin de que si vuelve a ingresar el mismo pueda ser presentado de forma idéntica. Se registra en el cuestionario el día y hora de comienzo del mismo.<br>El sistema actualiza el estado del cuestionario a "En Proceso". | |
| 4. El sistema presenta la pantalla de Cuestionario (wizard), posicionándose en el bloque (paso del wizard) que aún no ha sido respondido. | |
| 5. El actor contesta todas las preguntas que se le presentan en pantalla y presiona el botón Siguiente (o Finalizar si es el último paso). | |
| 6. El sistema valida que el actor haya respondido a todas las preguntas del bloque. | **6.A.** El actor no respondió a todas las preguntas.<br>**6.A.1.** El sistema muestra un mensaje de error indicando que preguntas no han sido respondidas.<br>**6.A.2.** El CU vuelve al punto 5 manteniendo el bloque y las preguntas que ya se habían respondido. |
| 7. El sistema guarda el bloque del cuestionario contestado en la base de datos. | |
| 8. Es el último paso del wizard. El sistema guarda los resultados del cuestionario (3).<br>El sistema presenta un mensaje indicando que el Cuestionario ha sido completado con éxito.<br>El sistema cambia el estado del cuestionario, pasándola a "Completo". | **8.A** Existen más bloques de preguntas.<br>**8.A.1** El sistema presenta la siguiente pantalla del wizard con un nuevo bloque de preguntas a contestar.<br>**8.A.2** El CU continúa en el paso 5. |
| 9. El CU termina. | |

* **Asociaciones de Inclusión:** No posee
* **Asociaciones de Extensión:** No Posee
* **Requerimientos Especiales:**
  * La combinación de teclas `<Shift><Tab>` retrocederán un campo.
  * El click y la tecla `<Enter>` tendrán el mismo efecto sobre un botón.
  * No importando el estado de la tecla `<bloqmayús>`, el ingreso de datos literales será SIEMPRE en mayúsculas.
* **Observaciones:**
  * `(1)` Cabe remarcar que cada cuestionario no tendrá las mismas preguntas, sino que aleatoriamente se tomarán 2 preguntas por factor de cada competencia a evaluar. Si la competencia a evaluar no posee definidos factores con al menos 2 preguntas, dicha competencia no podrá ser evaluada. Las preguntas en cada cuestionario se mostrarán en forma aleatoria, mezclando preguntas de los diferentes factores de las diferentes competencias. Con estas consideraciones el sistema ordena las preguntas y los agrupa en bloques (tomando el parámetro de cantidad de preguntas por cada paso).
  * `(2)` El tiempo máximo se mide de la siguiente manera: se toma la fecha y hora actual y se le resta la fecha y hora de la primera vez que ingresó a realizar el cuestionario, si este resultado es menor o igual que el tiempo máximo que tiene definido el cuestionario puede ingresar a realizarlo.
  * `(3)` **(Algoritmo para el cálculo del puntaje de los factores y competencias):**
    ```text
    Por cada competencia {
        Por cada factor de la competencia {
            Sumar todas las ponderaciones de las opciones de respuestas seleccionadas para las preguntas de dicho factor existentes en el cuestionario del candidato.
            Almacenar dicha suma dividido 2 como total del factor, en el factor.
        }
        Sumar todos los totales de los factores y dividirlo por la cantidad de factores evaluados para la competencia y guardarlos como total de la competencia.
    }
    ```
  * Las instrucciones del Cuestionario y los parámetros se toman de un repositorio de configuraciones del sistema.
