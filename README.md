# TicketScanApp

Proyecto académico para registrar gastos a partir de tickets. La app se desarrollará en Android Studio con Kotlin y Jetpack Compose. La API se desarrollará con FastAPI.

## Punto de partida

La etapa 01 fija el esquema y el contrato para que Josué pueda implementar la API base en la etapa 02. La app Android empieza en la etapa 03, cuando esté disponible esa API.

- [Reglas de arquitectura y verificación](AGENTS.md)
- [Ruta de construcción original](TicketScanApp_Ruta_de_Construccion.md)
- [Contrato de API y datos](docs/contrato-api.md)
- [Orden y responsables](TASKS.md)
- [Estado y evidencias](PROGRESS.md)

Josué usa Antigravity y Ricardo usa Codex. Ambos consultan TASKS.md y PROGRESS.md en main como plan compartido. El autor abre el pull request y el otro integrante revisa e integra. El procedimiento de relevo está en TASKS.md.

## Desarrollo local

1. En `api/`, instala `requirements.txt`, define `JWT_SECRET` con una clave propia de al menos 32 caracteres e inicia `python -m uvicorn app.main:app --port 8000`. Para probar localmente puedes usar la base SQLite predeterminada.
2. Abre `android/` en Android Studio con un JDK compatible con Gradle 9.6 y el SDK 37. En Windows, compila con `gradlew.bat assembleDebug`.
3. Ejecuta la variante debug en el emulador. Usa `http://10.0.2.2:8000/` por defecto. Para otra API, pasa `-Pticketscan.apiUrl=https://tu-api/` al compilar. HTTP local está habilitado únicamente en la variante debug.

Crea una cuenta de prueba desde Android y elige Cliente o Contador. Al iniciar sesión, la app consulta el perfil y abre la pantalla del rol correspondiente. La sesión se restaura al abrir la app y se elimina al cerrar sesión o al recibir un 401 en una solicitud autenticada.

## Procedencia

AGENTS.md y TicketScanApp_Ruta_de_Construccion.md se reproducen íntegros desde el proyecto de referencia. Josué (mushyJosu) incorporó ambos documentos al proyecto original. La ruta identifica el trabajo de Josué y Ricardo. Ricardo prepara esta base, el contrato revisado y el plan del repositorio compartido.
