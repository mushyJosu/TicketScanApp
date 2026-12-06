# Contrato de API y esquema de datos

Etapa 01. El diseño parte de la sección 4 de la [ruta de construcción](../TicketScanApp_Ruta_de_Construccion.md) y aplica las [reglas de arquitectura](../AGENTS.md). Las etapas de [TASKS.md](../TASKS.md) indican en qué orden implementar las entidades y rutas.

## Base de datos

| Tabla | Datos principales | Integridad |
| --- | --- | --- |
| users | id, name, email, password_hash, role, created_at | Correo único y normalizado en minúsculas. Roles cliente y contador. La contraseña se guarda como hash. |
| expenses | id, user_id, amount, expense_date, category, description, created_at, updated_at | user_id referencia a users. amount es NUMERIC(12, 2) y mayor que cero. Fecha del gasto de tipo DATE. |
| links | id, accountant_id, client_id, status, created_at, responded_at | Ambos usuarios referencian a users. Un vínculo por pareja. Estados pending, active, rejected y revoked. |
| month_reviews | id, accountant_id, client_id, month, reviewed_at | Una revisión por contador, cliente y mes. La API exige un vínculo activo. |
| devices | id, user_id, fcm_token, platform, created_at | Token único. Un alta repetida asigna el dispositivo al usuario autenticado. |
| contact_messages | id, user_id, name, email, message, created_at | Referencia a users en los mensajes recibidos desde una sesión autenticada. |

## Reglas de intercambio

- La API obtiene el usuario del JWT y comprueba el rol en las rutas protegidas. Los recursos de gastos se consultan por propietario. Las consultas del contador sobre un cliente requieren un vínculo activo.
- Según AGENTS.md, los montos en JSON son cadenas con dos decimales y en Android se representan como BigDecimal. El mes usa YYYY-MM. Las fechas de gasto usan YYYY-MM-DD.
- HTTP 401 indica autenticación faltante o inválida, 403 indica falta de permiso por rol o vínculo, 404 cubre gastos inexistentes o ajenos, 409 cubre duplicados y 422 cubre datos inválidos.
- Las credenciales de PostgreSQL, la clave JWT y la cuenta de servicio de Firebase se configuran en el entorno del backend.

## Entrega de la etapa 02

| Método y ruta | Acceso | Contrato mínimo |
| --- | --- | --- |
| GET /health | Público | 200 con el estado del servicio. |
| POST /auth/register | Público | Recibe name, email, password y role. 201 devuelve el usuario. 409 para correo duplicado y 422 para datos o rol inválidos. |
| POST /auth/login | Público | Recibe email y password. 200 devuelve access_token, token_type y user con id, name, email y role. 401 si las credenciales son incorrectas. |
| GET /users/me | Cliente o Contador autenticado | 200 devuelve id, name, email y role del usuario del token. 401 sin credenciales válidas. |

Para habilitar la etapa 03 se comprueban esas cuatro operaciones contra la API accesible desde Android. La prueba debe cubrir ambos roles, una contraseña incorrecta y una consulta de perfil sin token.

## Rutas de las etapas siguientes

| Etapa | Rutas previstas | Límite de acceso |
| --- | --- | --- |
| 04 | POST y GET /expenses, GET/PUT/DELETE /expenses/{expense_id}, GET /expenses/summary?month=YYYY-MM | Cliente, solo sus propios gastos. |
| 05 | OCR y confirmación de gasto reutilizan el contrato de la etapa 04 | El procesamiento de la imagen ocurre en el dispositivo. |
| 06 | POST /contact | Cualquiera de los dos roles autenticados. |
| 07 | POST/DELETE /devices, POST /links/invitations, GET /links/invitations/pending, POST /links/invitations/{id}/accept y /reject, GET /links/clients, GET /links/accountants, DELETE /links/{id} | Dispositivos del usuario actual. Contador invita y lista clientes. Cliente responde y puede revocar su vínculo. |
| 08 | GET /clients/{client_id}/summary?month=YYYY-MM, POST /clients/{client_id}/reviews | Contador con vínculo activo. Al marcar revisión se notifica al cliente. |

La baja de un dispositivo usa DELETE /devices/{id}. Los eventos de notificación conservan los nombres invitation_received y month_reviewed de la ruta original.
