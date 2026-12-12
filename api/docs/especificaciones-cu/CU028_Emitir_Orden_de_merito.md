### CU028 - Emitir Orden de mérito
* **Nro:** 028
* **Versión:** 1.1
* **Actores:** Consultor
* **Objetivo:** Emitir para un puesto o función particular el orden de mérito alcanzado por todos los candidatos.
* **Precondiciones:**
  * Actor autenticado en el sistema.
* **Postcondiciones:**
  * **Éxito:** El Orden de mérito se emite para el puesto seleccionado.
  * **Fracaso:** Imposibilidad de emitir el orden de mérito.

#### Flujos
| Flujo Principal | Flujo Alternativo |
| :--- | :--- |
| 1. El actor desea emitir el orden de mérito y selecciona del menú la opción Orden de Méritos. | |
| 2. El sistema presenta la pantalla en blanco para cargar los criterios de búsqueda del puesto para el cual se quiere emitir el orden de mérito:<br>• Código,<br>• Nombre del Puesto y<br>• Empresa<br>Además presenta un botón Aceptar y otro Cancelar. | **2.A** El actor presiona el botón Cancelar.<br>**2.A.1.** El CU termina. |
| 3. El actor ingresa datos en al menos uno de los criterios de búsqueda y presiona el botón Buscar. | |
| 4. El sistema presenta una lista de los puestos que coinciden con los criterios de búsqueda ingresado. Esta lista contiene:<br>• Código,<br>• Nombre del puesto,<br>• Empresa,<br>• Candidatos<br>• Evaluaciones Completas | |
| 5. El actor se posiciona en la grilla y selecciona un puesto pulsando en "Emitir el orden de mérito". | |
| 6. El sistema solicita se seleccione para que evaluación/es se decide emitir el orden de mérito o la opción TODAS. | **6.A** El puesto no posee evaluaciones.<br>**6.A.1** El sistema muestra un mensaje indicando dicha situación.<br>**6.A.2** El CU continúa en el paso 4 del flujo principal. |
| 7. El sistema emite el listado de los candidatos evaluados para el puesto.<br>• En el reporte se deben mostrar todos los candidatos asociados a las evaluación/es seleccionada/s.<br>• Se considera que el orden de mérito está conformado por aquellos candidatos cuyos cuestionarios han sido completados y que hayan alcanzado las ponderaciones mínimas definidas para cada competencia en el puesto. Ordenando por puntaje obtenido.<br>• El resto de candidatos se debe agrupar por estado del cuestionario.<br>• Se deben mostrar también aquellos candidatos que no hayan alcanzado las ponderaciones mínimas definidas para cada competencia.<br>Por cada candidato se debe mostrar:<br>• Tipo de documento<br>• Número de documento<br>• Apellido<br>• Nombre<br>• Puntaje Obtenido (1)<br>• Datos Adicionales (2) | |
| 8. El actor selecciona imprimir. | |
| 9. El sistema envía el listado a la impresora. | |
| 10. El CU termina. | |

* **Asociaciones de Inclusión:** No posee
* **Asociaciones de Extensión:** No Posee
* **Requerimientos Especiales:**
  * La combinación de teclas `<Shift><Tab>` retrocederán un campo.
  * El click y la tecla `<Enter>` tendrán el mismo efecto sobre un botón.
  * No importando el estado de la tecla `<bloqmayús>`, el ingreso de datos literales será SIEMPRE en mayúsculas.
* **Observaciones:**
  * `(1)` En el caso de cuestionarios que no estén Completos no se muestra este dato.
  * `(2)` En el caso de cuestionarios completos se debe indicar: Fecha Inicio, Fecha de Fin, Cantidad de Accesos. En el caso de cuestionarios incompletos: Fecha de Inicio, Último ingreso, Cantidad de Accesos.
