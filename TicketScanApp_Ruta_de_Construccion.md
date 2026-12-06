# TicketScanApp — Ruta de construcción y contexto

> **Equipo:** Josué (Jou) y Ricardo · **Materia:** Desarrollo de aplicaciones móviles (UPChiapas) · 

### Reglas de trabajo con Jou 

- Español. Explica **primero la implementación que se hará**
- Explica: qué es, por qué existe, qué se rompe sin ella y qué hace cada anotación o archivo importante para defender el proyecto. 
- Jou y Ricardo son principiante en desarrollo de app moviles y todavía le cuesta entender una feature solo. Ya entiende que *domain* es el QUÉ (contratos y casos de uso) y *data* es el CÓMO (implementaciones).
- Jou y Ricardo intentan **saber cada pieza primero**. Si dice que no sabe algo o tiene prisa, explícalo directo sin insistir.
- Prefieren entender la mayoría; quieren conversar de igual a igual.
- Su perfil es más de **backend**; no se consideran diseñadores.

---

## 1. Decisiones cerradas

| Tema | Decisión |
|---|---|
| Producto | App Android que escanea tickets (OCR local), registra gastos y muestra un dashboard mensual; un Contador revisa el resumen de sus Clientes vinculados |
| Roles | **Cliente** y **Contador**. El registro permite elegir uno de los dos; el servidor solo acepta esos dos valores (si no, 422). Ser Contador no da acceso a nada por sí solo: lo da el **vínculo aceptado** por el Cliente |
| Procesos | **P1** Registrar gasto (Cliente) · **P2** Vincular con contador (invitación → push → aceptar/rechazar) · **P3** Revisión mensual (Contador revisa y marca mes; Cliente recibe push que abre ese mes) |
| Hardware (3 tipos) | **Cámara** (respuesta única, escanear ticket) · **Vibración** (actuador, patrón de éxito y patrón de error) **Flash opcional al tomar la foto** (actuador, ayuda a tomar las fotos más claras). **No hay GPS ni ubicación** |
| Notificaciones | FCM con dos eventos: invitación recibida y mes revisado. Registro del dispositivo al iniciar sesión, desasociación al cerrar; permiso `POST_NOTIFICATIONS` en contexto; canal propio; al tocar abre la pantalla correspondiente |
| Local | **Room** para caché del dashboard (consulta sin conexión). **DataStore** para la sesión (token cifrado con Keystore) |
| Red | Retrofit 3 + **kotlinx.serialization** + OkHttp con interceptor. DTOs `@Serializable` que **no salen de data**; mappers a entidades de domain |
| DI | **Hilt** en todo (`@HiltViewModel`, `@Inject`, `@Binds`, `@Provides`, `@Singleton`) |
| Resultados | `Result<T>` de Kotlin (como el repo del profe), con errores tipados |
| Sin refresh token | El token expira y al recibir 401 se vuelve a Login (queda como ampliación) |
| Nombres de carpetas | Los del repo del profe: `datasources`, `repositories`, `entities`, `usescases`; en el domain del hardware, `model`. (La rúbrica dice `model/repository/usecase`: dejar una línea en el README) |
| Repositorio | **Un solo repo** con dos carpetas: `android/` y `api/`. README en la raíz con pasos, URL de la API y cuentas de prueba. Commits de **ambos, de richi y jou** desde el primer día |
| Referencia | Repo del profe: `https://github.com/alilopez37/kt_demohilt.git` (GPS con `callbackFlow`, respuesta única, actuador, feature con `LocalDataSource` que recibe repositorios de core) |

---

## 2. Orden de trabajo: ¿BD primero o Android Studio primero?

**Ninguna de las dos completa.** El orden que evita bloqueos es:

1. **Esquema de BD y contrato de endpoints** → ya están en la sección 4 de este archivo. Solo hay que revisarlos.
2. **Intentar tener toda la API desplegada como ejemplo:** `GET /health`, `POST /auth/register`, `POST /auth/login`, `GET /users/me`. La app necesita un endpoint real para probar el login.
3. **Proyecto Android:** Gradle, Hilt, `core` y la feature `auth` conectada a esa API (registro, login, logout, 401, navegación por rol).
4. **Rebanadas siguientes**, cada una con su API y su app: gastos + dashboard con Room → escaneo + hardware → Contáctame → dispositivos/push + vínculos → revisión mensual → calidad.

Razón: la app no puede probar nada real sin la API.

---

## 3. Módulos de la app Android

### 3.1 Árbol (paquete `com.upchiapas.ticketscan`)

```
com.upchiapas.ticketscan/
├── TicketScanApp.kt                  @HiltAndroidApp (crea el canal de notificaciones)
├── MainActivity.kt                   @AndroidEntryPoint (lee extras de la notificación)
├── ui/theme/
├── core/
│   ├── common/        AppException.kt (errores tipados), utilidades de fecha y mes
│   ├── di/            NetworkModule.kt, DatabaseModule.kt
│   ├── network/       AuthInterceptor.kt, UnauthorizedInterceptor.kt
│   ├── domain/        model/MonthlySummary.kt, CategoryTotal.kt, Category.kt (entidades compartidas)
│   ├── ui/components/ LoadingView, EmptyView, ErrorView (con reintento), OfflineBanner
│   ├── session/
│   │   ├── data/      DataStoreSessionStorage.kt, TokenCipher.kt
│   │   ├── domain/    SessionStorage.kt (interfaz), model/Session.kt, SessionEvents.kt
│   │   └── di/        SessionModule.kt (@Binds)
│   ├── database/      AppDatabase.kt (Room), conversores, CacheCleaner
│   ├── navigation/    Screen.kt (clase sellada), AppNavHost.kt, ClientNavGraph.kt, AccountantNavGraph.kt, DeepLinks.kt
│   ├── notifications/
│   │   ├── data/      DevicesApi.kt, FcmTokenDataSource.kt, DeviceRepositoryImpl.kt
│   │   ├── domain/    DeviceRepository.kt, usescases/ (RegisterDeviceUseCase, UnregisterDeviceUseCase)
│   │   ├── di/        NotificationsModule.kt
│   │   └── service/   TicketScanMessagingService.kt (FirebaseMessagingService), NotificationChannels.kt
│   └── hardware/
│       ├── camera/       data (CameraDataSource, CameraMapper, CameraRepositoryImpl) · domain (CameraRepository, model/RecognizedTextModel) · di (CameraModule)
│       ├── lightsensor/  data (LightSensorDataSource, LightSensorMapper, LightSensorRepositoryImpl) · domain (LightSensorRepository, model/LightLevel) · di (LightSensorModule)
│       └── actuator/     data (VibratorDataSource, ActuatorRepositoryImpl) · domain (ActuatorRepository, model/VibrationPattern) · di (ActuatorModule)
└── features/
    ├── auth/
    ├── expenses/
    ├── scan/
    ├── links/
    ├── review/
    └── contact/
```

Cada feature usa el mismo molde del profe:

```
features/<feature>/
├── data/
│   ├── datasources/{remote/{api, models, mapper}, local}/
│   └── repositories/
├── di/              <Feature>NetworkModule (@Provides del Api) y <Feature>RepositoryModule (@Binds)
├── domain/          entities/, repositories/ (interfaces), usescases/
└── presentation/    components/, screens/ (Screen + UiState), viewmodels/
```

### 3.2 Reglas de arquitectura (profe + rúbrica)

- El **ViewModel solo consume casos de uso**. Nunca repositorios, nunca DTOs.
- Las **interfaces de repositorio viven en domain**; las implementaciones en data. El contrato devuelve entidades de dominio dentro de `Result`, nunca DTOs.
- **Composables sin lógica**: reciben estado y callbacks. Observan con `collectAsStateWithLifecycle()`. `UiState` es un `data class` inmutable; el `MutableStateFlow` es **privado** y se expone como `StateFlow`.
- Hilt provee todo desde módulos en `di/`. `@Binds` = interfaz propia → su implementación (en `abstract class`). `@Provides` = lo que no se puede anotar (Retrofit, OkHttp, Room, `SensorManager`, `Vibrator`, el `Api` con `retrofit.create(...)`). `@Inject constructor` = clases propias (data sources, casos de uso, repos). `@ApplicationContext` solo en data/core.
- **Cómo se conecta el hardware con una feature** (patrón del profe): la feature no habla con Android. Su `LocalDataSource` recibe en el constructor los **repositorios de core** (interfaces) y su `RepositoryImpl` convierte los modelos de core en entidades de la feature:

```
Screen → ViewModel → UseCase → FeatureRepository (interfaz)
                                   ▲ la implementa
                         FeatureRepositoryImpl → FeatureLocalDataSource
                                   → CoreRepository (interfaz, p. ej. CameraRepository)
                                        ▲ la implementa
                              CoreRepositoryImpl → CoreDataSource → Android (Context)
```

- Mappers como funciones de extensión en data (`fun Dto.toDomain()`).
- Errores tipados: `AppException` (Network, Unauthorized, Forbidden, NotFound, Validation(mensaje), Unknown). Los repositorios traducen `HttpException`/`IOException` a estos tipos y la UI decide el mensaje.

### 3.3 Qué hace cada módulo de `core`

| Módulo | Responsabilidad |
|---|---|
| `network` | `AuthInterceptor` agrega `Authorization: Bearer` con el token (copia en memoria para no leer DataStore en cada petición). `UnauthorizedInterceptor` ante **401** emite un evento de sesión expirada, **ignorando `/auth/login` y `/auth/register`** (ahí un 401 significa credenciales incorrectas y no debe sacar de la app) |
| `session` | `SessionStorage` (**abstracción** donde se guardan token y rol). Implementación con DataStore; el **token va cifrado** con AES-GCM (clave del Keystore) vía `TokenCipher`. Si el descifrado falla → se trata como sin sesión. `SessionEvents` avisa a la navegación del 401 |
| `database` | `AppDatabase` de Room (caché del dashboard). `CacheCleaner` limpia todo al cerrar sesión (evita que otro usuario vea datos del anterior); las filas llevan `userId` |
| `navigation` | `Screen` con rutas por rol, `AppNavHost`, un grafo para Cliente y otro para Contador. Destino inicial según sesión (con pantalla de carga porque DataStore es asíncrono). Cerrar sesión o 401 → Login con `popUpTo` para que **Atrás no regrese** a pantallas protegidas |
| `notifications` | Registro/baja del dispositivo en la API, obtención del token FCM, `FirebaseMessagingService` que construye la notificación con canal propio y un `PendingIntent` con extras para abrir la pantalla correcta |
| `hardware/camera` | `CameraRepository.readText(imagePath: String): Result<RecognizedTextModel>`; ML Kit con `Task.await()` (coroutines-play-services); `Uri.fromFile(File(path))`, no `Uri.parse` |
| `hardware/lightsensor` | `LightSensorRepository.observeLight(): Flow<LightLevel>` con `callbackFlow` sobre `SensorManager` (sensor de luz); `awaitClose` desregistra el listener al salir de la pantalla. Si el teléfono no tiene el sensor, no se muestra aviso |
| `hardware/actuator` | `ActuatorRepository.vibrate(pattern)` con `Vibrator`; dos patrones: éxito (corto) y error (distinto). Es un patrón **como el actuador del profe** |

### 3.4 Features

| Feature | Proceso | Pantallas | Casos de uso | Endpoints |
|---|---|---|---|---|
| `auth` | Transversal | Splash, Login, Registro (con selector de rol) | `RegisterUseCase`, `LoginUseCase`, `LogoutUseCase`, `RestoreSessionUseCase` | `/auth/*`, `/users/me` |
| `expenses` | P1 | Dashboard, Confirmar gasto (+ Historial, Should) | `CreateExpenseUseCase`, `GetMonthlySummaryUseCase`, `RefreshSummaryUseCase`, `UpdateExpenseUseCase`, `DeleteExpenseUseCase` (UI = Should) | `/expenses*` |
| `scan` | P1 | Escanear | `ScanReceiptUseCase`, `ObserveLightLevelUseCase`, `GiveScanFeedbackUseCase` | (local) |
| `links` | P2 | Invitar (Contador), Clientes vinculados (Contador), Invitaciones (Cliente) | `SendInvitationUseCase`, `GetPendingInvitationsUseCase`, `RespondInvitationUseCase`, `GetLinkedClientsUseCase`, `RevokeLinkUseCase` (Should) | `/links/*` |
| `review` | P3 | Resumen de cliente + marcar revisado (Contador) | `GetClientSummaryUseCase`, `MarkMonthReviewedUseCase` | `/clients/{id}/*` |
| `contact` | Transversal | Contáctame | `SendContactMessageUseCase` | `/contact` |

Detalles por feature:

- **`scan`**: `ScanLocalDataSource` recibe `CameraRepository`, `LightSensorRepository` y `ActuatorRepository` (de core). `ScanRepositoryImpl` convierte a `ScannedText`. `ReceiptParser` vive en **domain** (Kotlin puro): busca el monto en la línea con **TOTAL** y, de respaldo, el monto más alto descartando EFECTIVO/CAMBIO/PAGO; valida con palabras clave (TOTAL, SUBTOTAL, IVA, EFECTIVO, TICKET); sin indicios suficientes → rechazo y **no se crea gasto**. La pantalla Escanear lanza `TakePicture` con `FileProvider` en caché (se usa **TakePicture con archivo**, no `TakePicturePreview`, porque la miniatura no alcanza para leer letra pequeña; comentarlo con el profe). Permiso de cámara: denegado → mensaje y reintento; **denegado permanente → botón a Ajustes**. El ViewModel **borra el archivo temporal en un `finally`**. El `ParsedReceipt` pasa a Confirmar como argumentos de navegación.
- **`expenses` con Room**: el dashboard se lee de Room como **fuente única de verdad** (`Flow`); `refresh()` pide `/expenses/summary` y guarda el resultado. Sin conexión se muestra lo cacheado con un banner; al volver la red, o con reintento/deslizar para refrescar, se actualiza. Se guarda por mes y `userId` (columna JSON del resumen con `kotlinx.serialization`).
- **`contact`**: el formulario (nombre, correo, mensaje) va a `POST /contact`; además botones con **Intents** para correo (`ACTION_SENDTO` `mailto:`), teléfono (`ACTION_DIAL`) y WhatsApp (`ACTION_VIEW` con enlace `wa.me`), controlando `ActivityNotFoundException` por si no está instalada. Los Intents **no cuentan como hardware**.
- **Estados**: toda pantalla maneja **carga, vacío y error con reintento** (componentes compartidos en `core/ui`).

### 3.5 Flujos clave

**Login → sesión → rol**: `LoginUseCase` → `AuthRepositoryImpl` guarda `Session(token, role, userId)` en `SessionStorage` → navegación al grafo del rol → `RegisterDeviceUseCase` obtiene el token FCM y llama `POST /devices` (guarda el `id` devuelto).

**Cerrar sesión**: `LogoutUseCase` → `DELETE /devices/{id}` → limpiar sesión → limpiar Room → Login sin posibilidad de volver con Atrás. Si falla la baja del dispositivo por red, igual se cierra la sesión local.

**401 en cualquier petición**: `UnauthorizedInterceptor` emite evento → limpia sesión → Login con mensaje. **403** no cierra sesión: solo muestra error en esa pantalla.

**Tocar una notificación**: el servicio arma un `PendingIntent` a `MainActivity` con extras (`type`, y `month` o `link_id`); `AppNavHost` navega a Invitaciones o al dashboard de ese mes. Si no hay sesión, primero Login (mejora opcional: recordar el destino).

**Permiso de notificaciones**: se explica en contexto (después del primer login, no al abrir la app) y se pide `POST_NOTIFICATIONS` (Android 13+). El canal se crea al iniciar la app (minSdk 26 ya exige canales).

### 3.6 Gradle, dependencias y manifest

Versiones **tomadas del repo del profe** (verificar al crear el proyecto): AGP 9.5.2 · Kotlin 2.3.10 · KSP 2.3.6 (debe coincidir con Kotlin; **KSP, no kapt**) · Hilt 2.60.1 · hilt-navigation-compose 1.2.0 · Retrofit 3.0.0 · Navigation Compose 2.8.7 · Compose BOM 2024.12.01 · minSdk 26 · JDK 21.
Cuidado con su Gradle: `compileSdk` 35 con `targetSdk` 37 (revisar, no copiar a ciegas); `hilt-android-testing` solo va en pruebas.

**Cambios respecto al repo del profe** (por la rúbrica): usar **kotlinx.serialization** (plugin de serialización con la misma versión de Kotlin + el convertidor oficial de Retrofit para kotlinx.serialization, **no Gson**) y agregar:

- **Room** (runtime, ktx y compilador con KSP) — verificar la última estable compatible con KSP 2.3.x.
- **DataStore Preferences**.
- **ML Kit Text Recognition** (modelo incluido) + **kotlinx-coroutines-play-services** (aporta `await()`).
- **Firebase BoM + firebase-messaging** (+ plugin `google-services` y `google-services.json`).
- **lifecycle-runtime-compose** (`collectAsStateWithLifecycle`).
- **OkHttp** (la versión que traiga Retrofit) y logging solo en debug.
- Pruebas: JUnit, `kotlinx-coroutines-test` (y Turbine si se quiere). Preferir **fakes** a librerías de mocks.
- Todo en el **Version Catalog** (`libs.versions.toml`).

**Manifest**: permisos `CAMERA`, `INTERNET`, `POST_NOTIFICATIONS`, `VIBRATE`; `uses-feature` de cámara con `required="false"`; `FileProvider`; el `MessagingService`; `allowBackup="false"` (o excluir DataStore en `data_extraction_rules`); `network_security_config` sin tráfico en claro (solo HTTPS).

---

## 4. API (FastAPI)

### 4.1 Estructura modular

```
api/
├── app/
│   ├── main.py                    registra routers, CORS no necesario (es app móvil)
│   ├── core/                      config.py (variables de entorno), security.py (hash y JWT), deps.py (get_current_user, require_role), database.py, errors.py
│   ├── modules/
│   │   ├── auth/       router · schemas · service · repository
│   │   ├── users/      (me)
│   │   ├── expenses/
│   │   ├── links/
│   │   ├── reviews/
│   │   ├── contact/
│   │   └── devices/
│   └── notifications/             fcm.py (firebase_admin)
├── requirements.txt · .env.example · README.md
```

Por módulo: `router` (HTTP) → `service` (reglas) → `repository` (SQL). Es la misma lógica de capas que en la app. **Stack:** FastAPI + SQLAlchemy + PostgreSQL (Supabase) desplegado en Render, como en el proyecto anterior de Jou.

### 4.2 Modelo de datos

| Tabla | Columnas | Restricciones |
|---|---|---|
| `users` | id, name, email, password_hash, role (`cliente`/`contador`), created_at | email único (en minúsculas) |
| `expenses` | id, user_id → users, amount `NUMERIC(12,2)`, expense_date `DATE`, category (`comida`/`super`/`transporte`/`otros`), description (opcional), created_at, updated_at | amount > 0; **nunca float** |
| `links` | id, accountant_id → users, client_id → users, status (`pending`/`active`/`rejected`/`revoked`), created_at, responded_at | único (accountant_id, client_id); se puede re-invitar si estaba `rejected` o `revoked` |
| `month_reviews` | id, accountant_id, client_id, month (`YYYY-MM`), reviewed_at | único (accountant_id, client_id, month) |
| `devices` | id, user_id → users, fcm_token, platform, created_at | fcm_token único: al registrar un token que ya existía se **reasigna** al usuario actual |
| `contact_messages` | id, user_id (opcional), name, email, message, created_at | — |

No se guardan coordenadas ni imágenes.

### 4.3 Seguridad

- **JWT** firmado (HS256) con secreto en variable de entorno. Claims: `sub` = id del usuario, `role`, `exp`. Sin refresh token, así que la vigencia del MVP es larga (por ejemplo 24 h); lo ideal sería 15–30 min con refresh (ampliación).
- **Contraseñas con hash** (bcrypt o argon2), mínimo 8 caracteres. Nunca se guardan ni se registran en texto plano.
- **Registro:** el campo `role` se valida con una lista permitida (`Literal["cliente","contador"]`); cualquier otro valor → **422**.
- **Autenticación:** dependencia `get_current_user` (valida firma y expiración, carga el usuario). **Autorización por rol:** dependencia `require_role("contador")`, etc., en **cada** endpoint protegido.
- **La identidad sale del token**, nunca de la URL ni del body. Ejemplo: `POST /expenses` no recibe `user_id`.
- **Propiedad:** un gasto ajeno se trata como **404** (no revela que existe). Un rol equivocado o un Contador sin vínculo activo es **403**.
- **Regla del vínculo:** toda consulta del Contador sobre un Cliente verifica en la BD que exista un `link` con estado `active`. Si no → 403. El rol del token no basta.
- **Códigos:** 200/201/204 éxito · 401 sin token o token inválido/vencido (y credenciales incorrectas en login) · 403 sin permiso · 404 no existe o no es tuyo · 409 conflicto (correo repetido, invitación ya pendiente o activa) · 422 validación.
- **Variables de entorno:** `DATABASE_URL`, `JWT_SECRET`, `FIREBASE_SERVICE_ACCOUNT_JSON` (cuenta de servicio de Firebase). **Nunca** en el repo ni en la app. `.env` y credenciales en `.gitignore`.
- No registrar tokens ni contraseñas en logs. Solo HTTPS (Render lo da).

### 4.4 Endpoints

| Método | Ruta | Rol | Descripción | Respuestas |
|---|---|---|---|---|
| GET | `/health` | público | Estado (sirve para "despertar" Render antes de la demo) | 200 |
| POST | `/auth/register` | público | `{name, email, password, role}` | 201 · 409 · 422 |
| POST | `/auth/login` | público | `{email, password}` → `{access_token, token_type, user{id,name,email,role}}` | 200 · 401 |
| GET | `/users/me` | cualquiera | Datos y rol de la cuenta | 200 · 401 |
| POST | `/expenses` | cliente | `{amount, expense_date, category, description?}` | 201 · 401 · 403 · 422 |
| GET | `/expenses?month=YYYY-MM` | cliente | Gastos propios del mes | 200 |
| GET | `/expenses/{id}` | cliente | Un gasto propio | 200 · 404 |
| PUT | `/expenses/{id}` | cliente | Actualiza (CRUD completo en API) | 200 · 404 · 422 |
| DELETE | `/expenses/{id}` | cliente | Elimina | 204 · 404 |
| GET | `/expenses/summary?month=YYYY-MM` | cliente | `{month, total, previous_month_total, by_category[], latest[], reviewed, reviewed_at}` | 200 |
| POST | `/links/invitations` | contador | `{client_email}`; si no es un Cliente registrado → error claro; envía push | 201 · 404 · 409 |
| GET | `/links/invitations/pending` | cliente | Invitaciones con nombre y correo del Contador | 200 |
| POST | `/links/invitations/{id}/accept` | cliente | Activa el vínculo | 200 · 404 |
| POST | `/links/invitations/{id}/reject` | cliente | Rechaza | 200 · 404 |
| GET | `/links/clients` | contador | Clientes con vínculo `active` | 200 |
| DELETE | `/links/{id}` | cliente | Revocar vínculo (Should) | 204 · 404 |
| GET | `/clients/{client_id}/summary?month=YYYY-MM` | contador | Resumen del cliente (misma forma que `/expenses/summary`) | 200 · 403 |
| POST | `/clients/{client_id}/reviews` | contador | `{month}` marca revisado y envía push al Cliente | 201 · 403 · 409 |
| POST | `/contact` | cualquiera | `{name, email, message}` | 201 · 422 |
| POST | `/devices` | autenticado | `{fcm_token, platform}` → `{id}` (reasigna el token si ya existía) | 201 |
| DELETE | `/devices/{id}` | autenticado | Desasocia el dispositivo | 204 |

Notas: los montos viajan como número decimal; el mes siempre es `YYYY-MM`; las categorías en la API van sin acentos (`super`) y la app las muestra con acentos. El resumen se calcula **en el servidor** con SQL (`SUM ... GROUP BY categoria`), no en el teléfono.

### 4.5 Push desde el backend

- SDK: **Firebase Admin SDK** (Python). Credenciales desde `FIREBASE_SERVICE_ACCOUNT_JSON`.
- Mensajes **solo de datos** con prioridad alta; la app construye la notificación (así controla el canal propio y el `PendingIntent`).
- Dos eventos: `invitation_received` (datos: `type`, `link_id`, nombre del Contador) y `month_reviewed` (datos: `type`, `month`).
- Se envía a **todos** los dispositivos del usuario; si FCM responde que un token ya no es válido, se elimina de `devices`.

### 4.6 Despliegue y documentación

- Render (servicio web, directorio raíz `api/`) + Supabase (PostgreSQL con SSL). Variables de entorno en el panel de Render.
- **Swagger/OpenAPI** ya viene en `/docs`: usar `tags`, modelos de respuesta y ejemplos, y probar con el botón **Authorize** (Bearer). Guardar también el OpenAPI/Postman en el repo.
- Plan gratuito = arranque en frío lento: tiempos de espera amplios en OkHttp y **llamar a `/health` antes de la demo**.
- **Ambos integrantes deben poder explicar cualquier endpoint** (rúbrica): repasar la tabla anterior entre los dos.

---

## 5. Checklist de la rúbrica

| # | Ítem (peso) | Cumplido cuando… |
|---|---|---|
| 1 | Requerimientos (10 %) | Documento v2 con 2 roles, 3 procesos, 23 historias, MoSCoW y los 13 wireframes insertados; la app corresponde al documento |
| 2 | Procesos (15 %) | P1, P2 y P3 se recorren completos con datos reales y entre roles; pantallas con carga, vacío y error con reintento |
| 3 | Auth y Contáctame (10 %) | Registro y login contra la API; validaciones en el ViewModel; errores del servidor visibles; token y rol detrás de `SessionStorage`; interceptor; sesión persiste; logout limpia y no vuelve con Atrás; 401 → Login; cada rol con sus destinos; Contáctame envía a la API y abre Intents |
| 4 | API (15 %) | Desplegada con HTTPS y BD; JWT y rol por endpoint (401/403); JSON consistente; endpoints mínimos (auth, users/me, contact, devices, CRUD); Swagger/Postman; ambos explican |
| 5 | Arquitectura (15 %) | `data/domain/presentation/di`; Composables sin lógica; `StateFlow` + `collectAsStateWithLifecycle`; UiState inmutable; ViewModel solo con casos de uso; interfaces en domain; Hilt desde `di/` |
| 6 | Red y Room (10 %) | Retrofit 3 + kotlinx.serialization + interceptor; DTOs `@Serializable` + mappers y DTOs no salen de data; Room cachea el dashboard y se ve sin conexión |
| 7 | Push (10 %) | Registro al login y baja al logout; Admin SDK ante evento real; permiso en contexto; canal propio; al tocar abre la pantalla; cuenta de servicio fuera de la app |
| 8 | Hardware (10 %) | Cámara, sensor de luz y vibración, cada uno tras una interfaz de domain (DataSource + RepositoryImpl en data) y usado desde casos de uso; permisos con rechazo y rechazo permanente; recurso liberado al salir |
| 9 | Calidad (5 %) | Pruebas con fakes (casos de uso y un ViewModel) que pasan; commits de ambos; README con pasos y URL de la API; Version Catalog |

---

## 7. Recortes si vas tarde (en este orden)

1. Detalles de abrir la pantalla exacta al tocar la notificación (dejar que abra la app).
2. Que el Room cachee más allá del resumen del mes (con el resumen basta).
3. Historial y eliminar desde la UI (ya son Should; la API conserva el CRUD).
4. Revocar vínculo (Should).
5. Pulido visual.

**No se recorta:** arquitectura con Hilt, API con autorización por rol, los tres procesos, los tres hardware (la rúbrica los pide) ni las pruebas mínimas. Si algo Must no alcanza a hacerse, **bájalo de prioridad en el documento antes de entregar** para que la app corresponda a lo que dice.

---

## 8. Riesgos y cuidados

- **Alcance grande para ~7 días:** trabajar por rebanadas y hacer commits desde el primer día.
- **Render gratuito** se duerme: despertarlo antes de la demo.
- **401 en login** no debe cerrar sesión (credenciales incorrectas).
- **Room y logout:** limpiar la caché al cerrar sesión; si no, otro usuario vería datos del anterior.
- **Token FCM** puede pertenecer a otro usuario del mismo teléfono: reasignarlo al hacer login.
- **No subir** `.env`, la cuenta de servicio de Firebase, `local.properties` ni credenciales.
- **TakePicture vs TakePicturePreview:** documentar la decisión y consultarla con el profe.
- **Nombres de carpetas** `usescases`/`entities` (como el profe) frente a `usecase`/`model` (rúbrica): una línea en el README.

