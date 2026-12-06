# AGENTS.md — TicketScanApp

Lee primero [TicketScanApp_Ruta_de_Construccion.md](TicketScanApp_Ruta_de_Construccion.md) antes de modificar o agregar código.

## Estructura del repositorio
- `api/` — Backend FastAPI + SQLAlchemy + PostgreSQL (Supabase).
- `android/` — App Android (Kotlin, Jetpack Compose, Hilt, Retrofit 3, Room, DataStore, ML Kit, CameraX, Firebase).

## Reglas de arquitectura (Android)
- Paquete base: `com.upchiapas.ticketscan`. `minSdk = 26`.
- Cada feature sigue 4 capas: `data/` (`datasources`, `repositories`), `di/`, `domain/` (`entities`, `repositories`, `usescases`), `presentation/` (`screens`, `viewmodels`).
- **DTOs no salen de `data/`:** usa `@Serializable` en `data/datasources/.../models/` y mapea a entidades de `domain/entities/`.
- **Errores:** mapea excepciones de red/HTTP con `toAppException()` (`core/common/AppException.kt`) y devuelve `Result<T>` desde repositorios y casos de uso.
- **Dinero:** usa `BigDecimal` en dominio y `String` con 2 decimales en DTOs/JSON. Nunca `Float` ni `Double`.
- **Hilt:** `@Binds` para interfaces propias, `@Provides` para librerías externas (Retrofit, Room, etc.). `@ApplicationContext` solo en `core/` o `data/`.
- **Room:** fuente única de verdad para el dashboard; toda fila lleva `userId` y se limpia con `CacheCleaner` en logout.
- **Hardware (`core/hardware/`):** únicamente 3 módulos: `camera/` (CameraX + ML Kit OCR), `flash/` (linterna) y `actuator/` (vibración). No agregar sensor de luz ni sonido.

## Reglas de arquitectura (API FastAPI)
- Cada módulo en `api/app/modules/<modulo>/` sigue `models.py`, `schemas.py`, `repository.py`, `service.py`, `router.py`.
- Registrar nuevos modelos y routers en `api/app/main.py`.
- La identidad siempre viene del JWT (`get_current_user` / `require_role`), nunca del body ni de la URL.
- Montos en BD: `Numeric(12, 2)`, nunca `Float`.

## Flujo de trabajo y verificación antes de hacer commit
1. Trabaja en una rama de feature (ej. `feat/nombre-modulo`), nunca directo en `main` sin compilar.
2. Verifica Android desde `android/`:
   ```bash
   ./gradlew assembleDebug
   ```
3. Verifica Python desde `api/`:
   ```bash
   python3 -m py_compile app/main.py app/modules/*/*.py
   ```
4. No subas archivos sensibles (`.env`, `google-services.json`, `local.properties`, credenciales Firebase).
