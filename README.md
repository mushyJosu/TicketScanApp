# TicketScanApp

Proyecto académico para registrar gastos a partir de tickets. La app usa Kotlin y Jetpack Compose en Android Studio. La API usa FastAPI y admite SQLite para desarrollo local y PostgreSQL para despliegue.

## Documentación

- [Reglas de arquitectura y verificación](AGENTS.md)
- [Ruta de construcción original](TicketScanApp_Ruta_de_Construccion.md)
- [Contrato de API y datos](docs/contrato-api.md)
- [Orden y responsables](TASKS.md)
- [Estado y evidencias](PROGRESS.md)

Consulta TASKS.md y PROGRESS.md para el orden y el estado de integración de las etapas.

## Desarrollo local

1. En `api/`, instala `requirements.txt`, define `JWT_SECRET` con una clave propia de al menos 32 caracteres e inicia `python -m uvicorn app.main:app --port 8000`. Para probar localmente puedes usar la base SQLite predeterminada.
2. Abre `android/` en Android Studio con un JDK compatible con Gradle 9.6 y el SDK 37. En Windows, compila con `gradlew.bat assembleDebug`.
3. Ejecuta la variante debug en el emulador. Usa `http://10.0.2.2:8000/` por defecto. Para otra API, pasa `-Pticketscan.apiUrl=https://tu-api/` al compilar. HTTP local está habilitado únicamente en la variante debug.

Crea una cuenta de prueba desde Android y elige Cliente o Contador. Al iniciar sesión, la app consulta el perfil y abre la pantalla del rol correspondiente. La sesión se restaura al abrir la app y se elimina al cerrar sesión o al recibir un 401 en una solicitud autenticada.

## Configuración y pruebas

- API. Ejecuta `python -m pytest` desde `api/` tras instalar `requirements.txt`. La API publica OpenAPI en `/docs`. Para PostgreSQL, configura `DATABASE_URL` con la URL de tu instancia y define `JWT_SECRET` en el entorno del servidor. Las tablas nuevas se crean al iniciar la API.
- Android. Desde `android/`, ejecuta `gradlew.bat assembleDebug testDebugUnitTest`. Con un emulador o dispositivo disponible, `gradlew.bat connectedDebugAndroidTest` ejecuta las pruebas instrumentadas.
- Firebase Cloud Messaging. Registra `com.upchiapas.ticketscan` en tu proyecto de Firebase, guarda su `google-services.json` en `android/app/` y recompila con un dispositivo que tenga Google Play Services. Configura `FIREBASE_SERVICE_ACCOUNT_JSON` en FastAPI con el contenido JSON de una cuenta de servicio del mismo proyecto. Mantén ambos archivos fuera del repositorio. Sin Firebase, los flujos de vínculos y revisión siguen disponibles en la app.
- Soporte. Define `ticketscan.supportEMAIL`, `ticketscan.supportPHONE` y `ticketscan.supportWHATSAPP` en las propiedades locales de Gradle para mostrar los accesos directos. Usa un número internacional con código de país para WhatsApp. El formulario se guarda en la API.

## Recorridos de verificación

1. Como cliente, registra un gasto y comprueba el total del mes. Detén la API y abre el mismo mes para comprobar la lectura de Room.
2. En un dispositivo con cámara trasera, fotografía un ticket, prueba el flash si está disponible y comprueba la confirmación háptica. Corrige el monto o la fecha si hace falta antes de guardar el gasto.
3. Envía un mensaje desde **Contáctame**. Si configuraste los canales de soporte, abre cada uno desde la pantalla para verificar el destino.
4. Crea una cuenta de contador y otra de cliente. Desde **Vínculos**, envía una invitación y acéptala desde la cuenta del cliente. Abre el resumen del cliente desde la cuenta del contador y marca el mes como revisado. En la del cliente, comprueba el estado en el dashboard y, con FCM configurado, abre el mes desde la notificación. Revoca el vínculo y comprueba que el contador perdió acceso.

## Procedencia

AGENTS.md y TicketScanApp_Ruta_de_Construccion.md se reproducen íntegros desde el proyecto de referencia. Josué (mushyJosu) incorporó ambos documentos al proyecto original. La ruta identifica el trabajo de Josué y Ricardo. Ricardo prepara esta base, el contrato revisado y el plan del repositorio compartido.
