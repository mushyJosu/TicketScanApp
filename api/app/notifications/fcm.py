import json
import logging
from threading import Lock

from sqlalchemy import select

from app.core.config import settings
from app.core.database import SessionLocal
from app.modules.devices.models import Device

logger = logging.getLogger("uvicorn.error.ticketscan.fcm")
_initialization = Lock()


def notify(user_id: int, title: str, body: str, data: dict[str, str]) -> None:
    event = data.get("type", "desconocido")
    if not settings.firebase_service_account_json:
        logger.warning("FCM %s: falta FIREBASE_SERVICE_ACCOUNT_JSON", event)
        return
    try:
        import firebase_admin
        from firebase_admin import credentials, messaging

        with _initialization:
            try:
                app = firebase_admin.get_app()
            except ValueError:
                app = firebase_admin.initialize_app(
                    credentials.Certificate(json.loads(settings.firebase_service_account_json)),
                )
        with SessionLocal() as db:
            devices = db.scalars(select(Device).where(Device.user_id == user_id)).all()
            if not devices:
                logger.info("FCM %s: el destinatario no tiene dispositivos registrados", event)
                return
            delivered_to_fcm = 0
            for device in devices:
                try:
                    messaging.send(messaging.Message(
                        token=device.fcm_token,
                        data={**data, "title": title, "body": body, "recipient": str(user_id)},
                        android=messaging.AndroidConfig(priority="high"),
                    ), app=app)
                    delivered_to_fcm += 1
                except messaging.UnregisteredError:
                    db.delete(device)
                    logger.info("FCM %s: se retiró un registro de dispositivo inválido", event)
                except Exception as error:
                    logger.warning("FCM %s: error de envío (%s)", event, type(error).__name__)
            db.commit()
            logger.info("FCM %s: Firebase aceptó %d de %d envíos", event, delivered_to_fcm, len(devices))
    except Exception as error:
        logger.error("FCM %s: no se pudo inicializar o completar el envío (%s)", event, type(error).__name__)
