from sqlalchemy import delete, select
from sqlalchemy.orm import Session

from app.modules.devices.models import Device


def by_token(db: Session, token: str):
    return db.scalar(select(Device).where(Device.fcm_token == token))


def remove(db: Session, device_id: int, user_id: int) -> bool:
    result = db.execute(delete(Device).where(Device.id == device_id, Device.user_id == user_id))
    db.commit()
    return bool(result.rowcount)
