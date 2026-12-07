# TicketScanApp

TicketScanApp es una app Android para registrar gastos a partir de tickets y consultar un resumen mensual. El cliente puede escanear un ticket, revisar el importe y la fecha detectados, registrar el gasto manualmente y eliminarlo si es necesario. Un contador vinculado puede consultar el resumen mensual y marcarlo como revisado.

## Arquitectura

| Componente | Implementación |
| --- | --- |
| Android (`android/`) | Kotlin y Jetpack Compose. Cada funcionalidad organiza la interfaz en `presentation`, las reglas y casos de uso en `domain`, las fuentes y repositorios en `data`, y las dependencias en `di` con Hilt. |
| Captura y lectura | CameraX controla la cámara y el flash. ML Kit extrae el texto del ticket en el dispositivo. La vibración confirma el resultado del escaneo. |
| Datos en Android | Retrofit y Kotlin Serialization se comunican con la API. Room conserva el resumen del dashboard por usuario para consultarlo sin conexión y DataStore conserva la sesión. |
| Backend (`api/`) | FastAPI organiza cada módulo en rutas HTTP, servicios, repositorios, modelos y esquemas. La API usa JWT y verifica el rol y el vínculo entre cliente y contador. |
| Datos y despliegue | SQLAlchemy usa SQLite para desarrollo local y PostgreSQL en Neon para el despliegue. Render ejecuta la API. Los importes se manejan con precisión decimal. |
| Notificaciones | Firebase Cloud Messaging avisa al cliente cuando recibe una invitación de un contador o cuando su mes queda revisado. |

## Ejecutar el proyecto

La versión integrada de la app está en la rama `feat/ricardo/finalizar-ticketscan`.

1. **API local.** Desde `api/`, instala las dependencias con `python -m pip install -r requirements.txt`. Configura `JWT_SECRET` con un valor propio de al menos 32 caracteres y ejecuta `python -m uvicorn app.main:app --port 8000`. La API ofrece `/health` para comprobar el arranque y `/docs` para consultar sus endpoints.
2. **Android.** Abre `android/` en Android Studio y ejecuta la variante `debug` en un emulador o en un celular. El emulador usa `http://10.0.2.2:8000/` para acceder a la API local. Para probar contra Render, agrega `ticketscan.apiUrl=https://ticketscanapp.onrender.com/` a `android/local.properties`.
3. **Notificaciones.** Coloca `google-services.json` en `android/app/` y define `FIREBASE_SERVICE_ACCOUNT_JSON` en el entorno del backend con la cuenta de servicio del mismo proyecto Firebase. En Render se configuran también `DATABASE_URL` y `JWT_SECRET`. Guarda las credenciales fuera del repositorio.

## Referencias técnicas

- [Ruta de construcción y arquitectura](TicketScanApp_Ruta_de_Construccion.md)
- [Contrato de la API](docs/contrato-api.md)

Proyecto académico de Josué y Ricardo para Desarrollo de Aplicaciones Móviles en UPChiapas.
