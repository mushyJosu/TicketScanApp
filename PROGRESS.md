# PROGRESS.md — TicketScanApp

Este archivo y [TASKS.md](TASKS.md) en main son el plan compartido por Codex y Antigravity. El estado incluido en un PR se hace efectivo al integrarlo.

## Estado actual

- **Etapa 01** · Configuración inicial, documentación y contrato. **Verificada** en main con el commit 02b0f18 de Ricardo.
- **Etapa 02** · API base. **Verificada** e integrada en main mediante el PR #2 (merge 1dfc9ef). Ricardo reprodujo las nueve pruebas con SQLite.
- **Evidencia de Josué para la etapa 02** · Compilación de sintaxis y nueve pruebas con SQLite aprobadas. Desde un emulador Pixel 6 Pro con Uvicorn y PostgreSQL 16 local verifiqué `GET /health`, `POST /auth/register`, `POST /auth/login` y `GET /users/me` para Cliente y Contador. Pasaron también los 401 previstos, el rechazo con 422 de contraseñas de siete caracteres y la comprobación de persistencia. [PR #2](https://github.com/mushyJosu/TicketScanApp/pull/2)
- **Etapa 03** · Android y autenticación. **Verificada** e integrada en main con el merge `52ba650`. [PR #3](https://github.com/mushyJosu/TicketScanApp/pull/3)
- **Etapa 04** · Gastos y Room. **En curso** para Josué. La API cubre el CRUD y el resumen mensual. La app incorpora registro manual, dashboard y caché de Room por usuario y mes. Pendiente la validación del flujo completo en el emulador antes de marcar listo el PR #4.

## Registro

| Fecha | Etapa | Responsable | Estado | Evidencia y siguiente acción |
| --- | --- | --- | --- | --- |
| 5 de diciembre de 2026 | 01 | Ricardo | Verificada | 02b0f18 en main. Documentos de referencia íntegros, esquema y contrato revisados, dependencias del plan y archivos excluidos comprobados. |
| 6 de diciembre de 2026 | 02 | Josué | Verificada | PR #2 integrado. Ricardo reprodujo nueve pruebas con SQLite. |
| 6 de diciembre de 2026 | 03 | Ricardo | Verificada | PR #3 integrado. Pasaron la compilación debug, 10 pruebas de Android y 13 de FastAPI. El flujo original se verificó en Pixel 6 con FastAPI y SQLite local. |
| 6 de diciembre de 2026 | 04 | Josué | En curso | CRUD de gastos propios comprobado con SQLite y PostgreSQL 16. Se verificaron montos, filtros y permisos. Pasaron la compilación debug y las 14 pruebas de FastAPI. |
| 6 de diciembre de 2026 | 04 | Josué | En curso | Resumen mensual comprobado con SQLite y PostgreSQL 16. Se verificaron meses vacíos, cambio de año, gastos recientes, roles y aislamiento. Pasaron 15 pruebas de FastAPI. |
| 6 de diciembre de 2026 | 04 | Josué | En curso | Pantallas de registro y dashboard adaptadas del prototipo de Figma. Pasaron la compilación de Android, las 10 pruebas unitarias y la compilación del APK de pruebas. La prueba instrumentada de Retrofit y Room pasó en el Pixel 6 Pro con respuestas HTTP simuladas. |

Cuando una etapa esté lista, su autor registra en el PR el resultado de sus pruebas, el avance de la etapa y el siguiente responsable. En main, el PR fusionado y esta bitácora son la evidencia del relevo. Si un bloqueo impide fusionar, se conserva la etapa actual y se identifica quién debe resolverlo. La automatización se detiene cuando todas las etapas se han integrado y verificado.
