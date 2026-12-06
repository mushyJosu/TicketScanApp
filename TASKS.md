# TASKS.md — TicketScanApp

Este plan sigue la sección 2 de TicketScanApp_Ruta_de_Construccion.md. Para implementarlo se aplica también AGENTS.md. Ricardo usa Codex y establece la base inicial. Josué usa Antigravity y se encarga de la API base y de la etapa completa de gastos y Room. Cada subtarea comienza cuando su dependencia está verificada en main.

| ID | Etapa y alcance | Responsable | Depende de | Evidencia para cerrar |
| --- | --- | --- | --- | --- |
| 01 | Configurar el repositorio, acreditar la documentación original y revisar esquema y contrato de endpoints. | Ricardo | Base inicial autorizada | Documentación de referencia íntegra, reglas de exclusión y contrato verificables en main. |
| 02 | Preparar la API base con salud, registro, login y perfil. Probar un endpoint accesible desde Android. | Josué | 01 | GET /health, POST /auth/register, POST /auth/login y GET /users/me comprobados contra el entorno acordado. |
| 03 | Configurar Android Studio, Gradle, Kotlin, Compose, Hilt, core y auth con la API base. | Ricardo | 02 | Compila. Registro, login, logout, sesión persistente, 401 y navegación por rol verificados. |
| 04 | Implementar el CRUD y resumen mensual en FastAPI y el registro de gasto y dashboard Android con Room. | Josué | 03 | Montos decimales, permisos por rol y propietario, y caché por usuario y consulta sin conexión comprobados. |
| 05 | Implementar escaneo con CameraX, OCR local, flash y vibración. | Ricardo | 04 | Captura, permisos, liberación de cámara y archivo temporal, extracción del ticket y confirmación de gasto verificadas. |
| 06a | Implementar POST /contact en FastAPI. | Josué | 05 | Persistencia, permisos y validación según el contrato comprobados. |
| 06b | Implementar Contáctame en Android. | Ricardo | 06a | Envío a la API y apertura de correo, teléfono y WhatsApp comprobados. |
| 07a | Implementar dispositivos, FCM e invitaciones y vínculos en FastAPI. | Josué | 06b | Alta y baja de dispositivos, envío de invitación, aceptación o rechazo y autorización por vínculo activo comprobados. |
| 07b | Implementar dispositivos, notificaciones y vínculos en Android. | Ricardo | 07a | Alta y baja según la sesión, permiso y canal FCM, invitación recibida y flujo Cliente–Contador verificados con dos cuentas. |
| 08a | Implementar resumen de cliente vinculado, marca de revisión mensual y emisión del evento FCM. | Josué | 07b | Resumen y revisión con vínculo activo, rechazo de accesos ajenos y evento de revisión comprobados. |
| 08b | Implementar revisión mensual en Android y apertura del mes desde la notificación. | Ricardo | 08a | Contador revisa el mes y Cliente recibe la notificación y abre el mes correcto. |
| 09a | Cerrar la calidad de la API y la documentación de arranque y despliegue. | Josué | 08b | Pruebas de P1–P3, autorización y PostgreSQL, OpenAPI y pasos reproducibles de arranque. |
| 09b | Cerrar la calidad de Android y validar de punta a punta con Josué. | Ricardo | 09a | Build y pruebas de casos de uso y ViewModel, flujos P1–P3, hardware en dispositivo y README actualizado. |

## Acuerdos de trabajo

- Lean la etapa en PROGRESS.md. Si la tarea activa es de Josué, Codex solo verifica el estado desde el remoto.
- Usen una rama por tarea. Ricardo puede usar feat/ricardo/03-android-auth como modelo. Una rama reutilizada debe pertenecer al mismo autor y tarea.
- Acuerden el contrato OpenAPI antes de cambiar la interfaz entre Android y la API. Avisen si ambos necesitan el mismo archivo.
- Corran las pruebas requeridas por AGENTS.md y las de cada cambio antes de publicar. Registren comandos, resultados, verificaciones que dependan de dispositivo o servicios y enlace de la rama o PR en PROGRESS.md.
- Cada integrante publica cambios revisables desde su cuenta de GitHub, con su identidad y fecha reales. Ricardo publica la base inicial en main. Los cambios posteriores se integran mediante PR a main. Una tarea se cierra cuando el resultado está integrado y su evidencia cumple el criterio de cierre.
- Mantengan los secretos, archivos locales y artefactos fuera de Git. Para hardware, apliquen AGENTS.md y las decisiones cerradas de la ruta.
