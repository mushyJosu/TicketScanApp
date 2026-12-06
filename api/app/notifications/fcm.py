import json
import logging
from threading import Lock

from sqlalchemy import select

from app.core.config import settings
from app.core.database import SessionLocal
from app.modules.devices.models import Device

logger = logging.getLogger(__name__)
_initialization = Lock()


def notify(user_id: int, title: str, body: str, data: dict[str, str]) -> None:
    if not settings.firebase_service_account_json:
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
            for device in devices:
                try:
                    messaging.send(messaging.Message(
                        token=device.fcm_token,
                        data={**data, "title": title, "body": body, "recipient": str(user_id)},
                        android=messaging.AndroidConfig(priority="high"),
                    ), app=app)
                except messaging.UnregisteredError:
                    db.delete(device)
                except Exception as error:
                    logger.warning("No se pudo enviar una notificación FCM (%s)", type(error).__name__)
            db.commit()
    except Exception as error:
        logger.error("No se pudo inicializar o completar el envío FCM (%s)", type(error).__name__)
