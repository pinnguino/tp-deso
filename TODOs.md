# Pendientes

## Fuera de alcance de esta entrega

- **CU007 - Exportar Resultados**: no está expuesto por API y no figura en la lista obligatoria de
  `docs/enunciado-deso.md`.
- **CU033 - Generar pregunta con IA**: es opcional en el enunciado y no está implementado.
- **Frontend Next.js**: falta construirlo. El contrato detallado está en `docs/contrato-api-frontend.md`.

## Decisiones a documentar en el informe

- Autenticación local con BCrypt en lugar del LDAP de CU001, paso 5.
- Vigencia de sesión de 8 horas y parámetros `app.cuestionario.*` definidos por el equipo.
- Sin validación de rol en el backend: el frontend usa `tipoUsuario` para ocultar menús.
- H2 en memoria para desarrollo; los scripts de esquema y datos están en `src/main/resources/db/`.
