### CU001 - Autenticar usuario
* **Nro:** 001
* **Versión:** 1.1
* **Actores:** Usuario No Autenticado
* **Objetivo:** Realizar la autenticación del usuario y en base a su perfil realizar la autorización a las funcionalidades que el usuario posee acceso en el sistema.
* **Precondiciones:** Ninguna
* **Postcondiciones:**
  * **Éxito:** Aparece la pantalla de trabajo.
  * **Fracaso:** Imposibilidad de trabajar en el sistema.

#### Flujos
| Flujo Principal | Flujo Alternativo |
| :--- | :--- |
| 1. El actor desea trabajar en el sistema. | |
| 2. El sistema presenta la pantalla para autenticar al usuario solicitando que seleccione en primer término el tipo de acceso:<br>• Ingresar como usuario consultor<br>• Realizar cuestionario | |
| 3. El actor selecciona "Ingresar como usuario". | **3.A.** El actor selecciona "Realizar cuestionario".<br>**3.A.1** El usuario ingresa:<br>• Tipo número de documento y<br>• clave.<br>**3.A.2** El sistema comprueba que exista un candidato para ese tipo y número de documento y un cuestionario activo o en proceso asociado al mismo; y que la clave ingresada corresponda al cuestionario en cuestión.<br>&nbsp;&nbsp;&nbsp;**3.A.2.1** No existe el candidato o un cuestionario activo o en proceso o la clave no se corresponde.<br>&nbsp;&nbsp;&nbsp;**3.A.2.2** El sistema muestra el mensaje de error *"Los datos ingresados no son válidos o no existe un cuestionario para el Candidato"*.<br>&nbsp;&nbsp;&nbsp;**3.A.2.3** El actor cierra la pantalla de error.<br>&nbsp;&nbsp;&nbsp;**3.A.2.4** El sistema blanquea los campos.<br>&nbsp;&nbsp;&nbsp;**3.A.2.5** El CU continúa en el paso 3.A.<br>**3.A.3** El sistema presenta la pantalla principal invocando al *"CU026 - Completar Cuestionario"*.<br>**3.A.4** El CU continúa en el paso 7. |
| 4. El usuario ingresa:<br>• nombre de usuario, y<br>• contraseña. | |
| 5. El sistema valida que el usuario y contraseña son correctos comprobando dicha información en el LDAP de la organización. | **5.A.** El usuario o la contraseña son inválidos.<br>**5.A.1** El sistema muestra el mensaje de error: *"El usuario o la contraseña no son válidos"*.<br>**5.A.2** El actor cierra la pantalla de error.<br>**5.A.3** El sistema blanquea los campos.<br>**5.A.4** El CU continúa en el paso 4. |
| 6. El sistema presenta la pantalla principal activando todas las opciones del perfil Consultor. | |
| 7. El CU termina. | |

* **Asociaciones de Inclusión:** No posee
* **Asociaciones de Extensión:** No posee
* **Requerimientos Especiales:**
  * La combinación de teclas `<Shift> <Tab>` retrocederá un campo.
  * No importando el estado de la tecla `<bloqmayús>`, el ingreso del identificador de usuario será SIEMPRE en mayúsculas.
  * La contraseña y la clave se visualizarán con asteriscos (`*`).
  * El LDAP posee definido una longitud máxima para el identificador de usuario de 15 caracteres y una contraseña de 20 caracteres máximo.
* **Observaciones:**
  * En cualquier flujo del caso de uso el actor puede presionar el botón Salir.
  * En cualquier flujo del caso de uso el actor debe poder volver a seleccionar si desea autenticarse como Usuario o para realizar un cuestionario.
  * Cualquier funcionalidad del sistema debe percibirse como una extensión de este CU. Por razones de practicidad tal situación no ha sido consignada en el diagrama.
