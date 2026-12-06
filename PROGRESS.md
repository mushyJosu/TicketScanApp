# PROGRESS.md — TicketScanApp

Este archivo y [TASKS.md](TASKS.md) en main son el plan compartido por Codex y Antigravity. El estado incluido en un PR se hace efectivo al integrarlo.

## Estado actual

- **Etapa 01** · Configuración inicial, documentación y contrato. **Verificada** en main con el commit 02b0f18 de Ricardo.
- **Etapa 02** · API base. **Habilitada** para Josué. Debe implementar y comprobar salud, registro, inicio de sesión y perfil con el [contrato de API y datos](docs/contrato-api.md).
- **Evidencia de la rama de etapa 02** · Compilación de sintaxis y seis pruebas con SQLite aprobadas. Verificadas por HTTP local las cuatro rutas con Uvicorn, ambos roles, contraseña incorrecta y perfil sin token. Falta la prueba con PostgreSQL en el entorno accesible desde Android.
- **Revisor e integrador de la etapa 02** · Ricardo. Cuando Josué abra el PR listo para revisión, Codex lo revisa antes de volver a evaluar si le toca desarrollar.
- **Etapa siguiente** · 03 — Android y autenticación, a cargo de Ricardo. Depende de que el resultado de la etapa 02 esté integrado y verificado en main.

## Registro

| Fecha | Etapa | Responsable | Estado | Evidencia y siguiente acción |
| --- | --- | --- | --- | --- |
| 5 de diciembre de 2026 | 01 | Ricardo | Verificada | 02b0f18 en main. Documentos de referencia íntegros, esquema y contrato revisados, dependencias del plan y archivos excluidos comprobados. |
| — | 02 | Josué | Habilitada | Implementar la API base y entregar un PR listo para revisión de Ricardo con pruebas y evidencia de integración. |

Cuando una etapa esté lista, su autor registra en el PR el resultado de sus pruebas, el avance de la etapa y el siguiente responsable. En main, el PR fusionado y esta bitácora son la evidencia del relevo. Si un bloqueo impide fusionar, se conserva la etapa actual y se identifica quién debe resolverlo. La automatización se detiene cuando todas las etapas se han integrado y verificado.
