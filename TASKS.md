# TASKS.md — TicketScanApp

Este plan sigue la sección 2 de TicketScanApp_Ruta_de_Construccion.md. Para implementarlo se aplica también AGENTS.md. Ricardo usa Codex y establece la base inicial. Josué usa Antigravity y se encarga de la API base y de la etapa completa de gastos y Room. Cada subtarea comienza cuando su dependencia está verificada en main.

Para el cierre del 6 de diciembre de 2026, Ricardo reúne las etapas 04 a 09 en un solo PR, en orden de construcción y conservando los commits de Josué de la etapa 04. La automatización de Codex queda pausada durante este cierre. PROGRESS.md registra la verificación y los pendientes de integración.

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

- Los únicos archivos de planificación compartidos son [TASKS.md](TASKS.md) y [PROGRESS.md](PROGRESS.md) en origin/main. Codex y Antigravity consultan esas versiones al sincronizar. Los borradores locales se usan para preparar cambios en su rama.
- Cada integrante usa su propia cuenta de GitHub, con su identidad y fecha reales. Cada etapa tiene una rama feat/ricardo/<id>-<tema> o feat/josue/<id>-<tema> y un pull request hacia main. Las reglas de arquitectura y pruebas de [AGENTS.md](AGENTS.md) siguen aplicando.
- Acuerden el contrato OpenAPI antes de cambiar la interfaz entre Android y la API. Avisen si necesitan tocar el mismo archivo. Mantengan credenciales, archivos locales y artefactos fuera de Git.

## Relevo por pull request

1. **Autor.** Tras probar la etapa, actualiza PROGRESS.md en su rama con el resultado, la evidencia y la etapa que seguiría. Abre un PR hacia main con título [ID] Nombre de la etapa, usando la plantilla. El PR queda listo para revisión cuando las pruebas están registradas y deja explícito cualquier bloqueo.
2. **Revisor e integrador.** Al sincronizar, ambos agentes revisan primero los PR listos de la etapa activa, incluso si todavía esperan una dependencia para programar. Ricardo revisa e integra los PR de Josué. Josué revisa e integra los de Ricardo. El autor atiende las correcciones en su propia rama.
3. **Integración.** El revisor verifica autoría, alcance, dependencias, resultado de pruebas, estado de la rama y ausencia de conflictos. Si cumple, fusiona por la opción Create a merge commit de GitHub para conservar los commits originales. Verifica en main tanto la fusión como la actualización de PROGRESS.md. La siguiente etapa queda habilitada en ese momento. No se necesita un commit adicional para registrar el relevo.
4. **Bloqueo.** Un PR en borrador, con pruebas pendientes, divergente o con conflictos sigue en la etapa actual. El revisor informa el problema y quién debe resolverlo. Si faltan permisos de fusión, el propietario integra cuando se hayan comprobado las condiciones. Si hay dos PR candidatos para la misma etapa, los autores acuerdan cuál queda listo.
