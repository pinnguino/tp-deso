# DISEÑO DE SISTEMAS - TRABAJO PRÁCTICO 2026
**Universidad Tecnológica Nacional - Facultad Regional Santa Fe**  
**Ingeniería en Sistemas de Información**  
**Asignatura:** Diseño de Sistemas de Información (`TP-2026`)

---

## Tabla de contenidos

| Sección | Página |
| :--- | :---: |
| **DESCRIPCIÓN DEL PROBLEMA** | 1 |
| **OBJETIVO** | 3 |
| **ALCANCES** | 3 |
| **PAUTAS PARA EL DESARROLLO DEL TP** | 3 |
| **CRONOGRAMA** | 5 |
| **CONSIDERACIONES FINALES** | 6 |
| **ANÁLISIS** | 6 |
| Diagrama de Casos de Usos | 6 |
| Especificación de Casos de Usos | 9 |

---

## Descripción del Problema

La consultora **"Capit@l Humano"** es una consultora de recursos humanos de vanguardia de la República Argentina, focalizada en el mercado de las TIC. "Capit@l Humano" pone a disposición de las grandes corporaciones las mejores prácticas en procesos y provisión de servicios de Recursos Humanos.

La consultora, observando la importante demanda que posee para la selección de recursos humanos especializados en TICs, ha decidido hacer uso de las tecnologías para "agilizar" parte del proceso de evaluación que se realiza sobre los candidatos.

Uno de los test del proceso de selección que la consultora decidió informatizar es la evaluación de determinadas **competencias técnicas** (dependientes del perfil buscado) y **competencias actitudinales** (dependientes de la empresa que contrata los servicios de "Capit@l Humano").

Este tipo de test se conforma con preguntas cerradas con elección de una única respuesta (*multiple-choice* de una sola opción). Las opciones que posee cada pregunta pueden ser configuradas al momento de definir las mismas. Por ejemplo: en una pregunta las opciones podrían ser: *verdadero - falso*, en otras preguntas las opciones podrían ser: *malo - regular - bueno - muy bueno - excelente*.

Las competencias, tanto técnicas como actitudinales, se componen de diferentes **factores**, donde cada uno de los factores posee las preguntas asociadas al mismo. A continuación se presenta un ejemplo de una competencia técnica con sus factores y preguntas asociadas (no se muestran las opciones de cada pregunta):

| Competencia | Factor | Preguntas |
| :--- | :--- | :--- |
| **Gestión de Proyectos** | **Gestión del alcance** | ¿La descomposición de estructura de trabajo (WBS) forma parte de la definición del alcance? |
| | | ¿Cuándo se define un alcance, debe definirse una línea base de los requerimientos? |
| | **Gestión del tiempo** | En el cronograma de un proyecto, ¿qué significa que una actividad sea del tipo "fin a comienzo"? |
| | | ¿La metodología de "Valor Ganado" permite predecir cuánto dinero se gastará en un proyecto según los avances que el mismo tenga a la fecha? |

A continuación se presenta un ejemplo de una competencia actitudinal con dos factores y una pregunta asociada a cada uno de ellos:

| Competencia | Factor | Preguntas |
| :--- | :--- | :--- |
| **Lealtad** | **Credibilidad** | Con cuál de las siguientes frases te identificas más en tu vida profesional:<br>a) Soy digno de confianza, porque a través de mis hechos profesionales lo demuestro.<br>b) Cumplo de manera íntegra con lo que se me pide en el trabajo.<br>c) Guardo los intereses de la empresa sobre cualquier situación que pudiera afectarla.<br>d) Soy solidario con mis compañeros de trabajo buscando el bien de la empresa.<br>e) En mis actividades profesionales asumo todos los compromisos que contraigo. |
| | **Compromiso** | Para mí el logro de objetivos colectivos es importante porque:<br>a) Gracias a mi desempeño cotidiano mis compañeros de trabajo confían en mí.<br>b) Me gusta comprometerme con los proyectos que me asignan en el trabajo.<br>c) La información que se genera en mi puesto la resguardo para el mejor uso por parte de la empresa.<br>d) Soy partidario de ayudar a mis compañeros de trabajo, con tal de beneficiar los intereses laborales.<br>e) Cuando me asignan proyectos estratégicos para la empresa, me hago cargo de ellos totalmente. |

Ante la solicitud de las empresas de cubrir un determinado puesto, la consultora creará los puestos buscados y a los mismos se les asociará qué puntaje mínimo debe obtener un candidato en cada competencia solicitada para ajustarse al mismo.

Dado que la consultora ya posee un sistema de gestión de candidatos y CV, la nueva aplicación que se desarrollará para automatizar uno de los diferentes tipos de test del proceso de selección importará la lista de candidatos desde el sistema de gestión de Candidatos y CV. A su vez, una vez concluidos los test, existirá una opción para exportar los resultados obtenidos por los candidatos al sistema de "Gestión de candidatos y CV".

Los consultores asociarán qué candidatos pueden aplicar al puesto requerido por la empresa y les notificarán a los mismos (vía telefónica) que deben completar el cuestionario (vía web o asistiendo a las oficinas de la consultora).

Una vez que un candidato completa el cuestionario, el sistema, a través de un reporte gráfico, deberá permitir mostrar el comparativo entre lo requerido para el puesto versus lo obtenido por el candidato. Esta información será exclusiva de los consultores. A su vez, existirá otro reporte que mostrará para una función o puesto, los resultados obtenidos por los diferentes candidatos ordenados por orden de mérito.

Al momento de ingresar un candidato a completar el cuestionario, el mismo deberá autenticarse en el sistema y la aplicación le mostrará el cuestionario a completar. Todo candidato puede tener un solo cuestionario activo. Cabe remarcar que un candidato puede dejar parcialmente contestado un cuestionario y retirarse de la aplicación, para volver luego a continuar con la contestación de las preguntas restantes.

Las preguntas se mostrarán en pantalla en bloques de una cantidad especificada. Una vez que un candidato completa un bloque no puede regresar a modificar alguna pregunta del mismo, ni tampoco puede regresar a ver qué ha respondido en las preguntas de dicho bloque.

Cabe remarcar que cada cuestionario no tendrá las mismas preguntas, sino que aleatoriamente se tomarán 2 preguntas por factor de cada competencia a evaluar. Si la competencia a evaluar no posee definidos factores con al menos [2] preguntas, dicha competencia no podrá ser evaluada. Las preguntas en cada cuestionario se mostrarán en forma aleatoria, mezclando preguntas de los diferentes factores de las diferentes competencias.

---

## Objetivo

El objetivo del presente proyecto es la realización de una herramienta o plataforma que permita gestionar el proceso de evaluación de candidatos a diferentes puestos vacantes.

---

## Alcances

Análisis, diseño, programación, prueba y depuración de un sistema con la siguiente funcionalidad:
* Autenticación en la aplicación.
* Importación de Candidatos.
* Exportación de resultados.
* Gestión de puestos o funciones. Creación con GenAI.
* Gestión de competencias.
* Gestión de factores.
* Gestión de preguntas. Creación con GenAI.
* Gestión de opciones de respuestas.
* Evaluar a candidatos.
* Completar cuestionarios.
* Reporte comparativo.
* Reporte por orden de mérito.

---

## Pautas para el desarrollo del TP

1. El Trabajo Práctico es grupal.
2. Consiste en el diseño de un sistema utilizando metodología orientada a objetos, más la programación de algunos CU del sistema.
3. Los grupos estarán formados por 4 (CUATRO) alumnos. No es necesario que los alumnos cursen la materia en el mismo turno.
4. Cada grupo tiene asignado un docente auxiliar quien se encargará de realizar el seguimiento del grupo y corregirá las entregas parciales y finales del TP. El auxiliar guiará al grupo respecto de la conveniencia de avanzar con el diseño.
5. En la Planificación del TP, se consignan ocho puntos de control: siete parciales y una entrega final. El incumplimiento de cualquiera de los objetivos establecidos en dichos puntos en tiempo y forma, dejará **LIBRES** a los integrantes del grupo (ver Cronograma).
6. Si el docente auxiliar lo considera necesario puede convocar a un grupo para realizar un coloquio a fin de decidir sobre la aprobación de una etapa.
7. Las consultas referentes al enunciado y a la confección del TP propiamente dichas serán dirigidas al docente auxiliar asignado. Cada docente auxiliar dará al menos una consulta semanal en horario de clase.
8. Para las consultas se utilizará el correo oficial de la práctica `disenio.utn.frsf@gmail.com` y/o a través de Teams (previo acuerdo).
9. La programación se realizará en lenguaje que soporte programación OO a elección de cada grupo y sobre base de datos relacional.
10. El desarrollo del sistema deberá adecuarse al diseño. Caso contrario el TP no estará aprobado.

### Conformación de grupos

La conformación de grupos se hará mediante correo electrónico, un alumno por grupo deberá enviar un correo electrónico a la dirección `disenio.utn.frsf@gmail.com` con la siguiente información:
* Nombre del grupo.
* Por cada integrante:
  * Correo electrónico.
  * Número de legajo.
  * Comisión a la que fue inscripto (tarde o noche).

A cada grupo conformado se le asignará un docente auxiliar quien se encargará de realizar el seguimiento del grupo y corregirá las entregas parciales y finales del TP. El auxiliar guiará al grupo respecto de la conveniencia de avanzar con el diseño.

Una vez confirmado el grupo los alumnos pueden comenzar a realizar entregas en caso de ser necesario. La conformación del grupo será confirmada mediante correo electrónico donde cada grupo recibirá un número de identificación junto con el nombre del docente auxiliar asignado para su seguimiento.

---

## Cronograma

A continuación se consignan las etapas en las que se ha dividido el desarrollo del TP y sus correspondientes fechas de entrega. El TP puede ser (y de hecho se recomienda) entregado y corregido cada vez que el grupo finalice alguna instancia propia de la metodología. De esta forma al hacer la entrega parcial los alumnos pueden estar seguros respecto de la aprobación del mismo. Para obtener la aprobación del TP será necesario cumplir con los siguientes requisitos:

| Etapa | Descripción y Entregables | Fecha Tope de ENTREGA |
| :---: | :--- | :---: |
| **1** | **Diseño:**<br>• Diseño de Entradas<br>• Diseño de Salidas<br>De los siguientes casos de uso:<br>- `CU025` - Evaluar a Candidatos<br>- `CU020` - Gestionar Preguntas<br>- `CU021` - Dar de Alta pregunta<br>- `CU023` - Dar de baja pregunta<br>- `CU008` - Gestionar Puestos<br>- `CU009` - Dar de alta puesto<br>- `CU026` - Completar cuestionario<br>- `CU027` - Emitir reporte comparativo<br>- `CU028` - Emitir orden de mérito | **08/05/2026** |
| **2** | **Diseño:**<br>• Diagrama de clases (1era entrega) | **29/05/2026** |
| **3** | **Diseño:**<br>• Diagrama de clases (final) | **03/07/2026** |
| **4** | **Diseño:**<br>• Diagrama entidad relación | **30/08/2026** |
| **5** | **Diseño:**<br>• Diagrama de Secuencia de los siguientes casos de uso (1era entrega):<br>- `CU025` - Evaluar a Candidatos<br>- `CU020` - Gestionar Preguntas<br>- `CU023` - Dar de alta pregunta | **25/09/2026** |
| **6** | **Diseño:**<br>• Diagrama de despliegue<br>• Diagrama de Secuencia de los siguientes casos de uso (2da entrega):<br>- `CU026` - Completar cuestionario<br>- `CU028` - Emitir orden de mérito | **16/10/2026** |
| **7** | **Implementación** de los siguientes casos de uso:<br>- `CU020` - Gestionar Preguntas<br>- `CU028` - Emitir orden de mérito | **06/11/2026** |
| **8** | **Implementación** de los CU con diagramas de secuencia (entregados en las etapas 5 y 6)<br>**Entrega Final:**<br>• Documentación del sistema<br>• Programa funcionando<br>• Código fuente | **20/11/2026** |

Si fuera necesario aclarar puntos sobre el TP una vez que ha sido entregado para la corrección final de la etapa se podrá convocar a los alumnos a un coloquio.

> **IMPORTANTE:** Los plazos consignados son plazos máximos. Los trabajos podrán presentarse en forma anticipada.

---

## Consideraciones finales

A lo largo del desarrollo del TP, los alumnos deben tener presente que las etapas aprobadas probablemente deberán ser modificadas con posterioridad.

En la información presentada se han obviado algunos aspectos de la problemática planteada con el objeto de simplificar la situación y obtener un nivel de complejidad acorde a un Trabajo Práctico, recordando que el objetivo del TP es que el alumno aplique los conocimientos adquiridos durante las clases y los integre con los contenidos de otras materias de la carrera.

Los casos de uso `002` al `005` no forman parte del presente trabajo práctico, por lo cual no se incluyen en las especificaciones.
