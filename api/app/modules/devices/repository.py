from sqlalchemy import delete, select
from sqlalchemy.exc import IntegrityError
from sqlalchemy.orm import Session

from app.modules.devices.models import Device


def by_token(db: Session, token: str):
    return db.scalar(select(Device).where(Device.fcm_token == token))


def remove(db: Session, device_id: int, user_id: int) -> bool:
    result = db.execute(delete(Device).where(Device.id == device_id, Device.user_id == user_id))
    db.commit()
    return bool(result.rowcount)


def register(db: Session, user_id: int, fcm_token: str, platform: str) -> int:
    row = by_token(db, fcm_token)
    if row is None:
        row = Device(fcm_token=fcm_token, platform=platform, user_id=user_id)
        db.add(row)
    else:
        row.user_id = user_id
        row.platform = platform
    try:
        db.commit()
    except IntegrityError:
        db.rollback()
        row = by_token(db, fcm_token)
        if row is None:
            raise
        row.user_id = user_id
        row.platform = platform
        db.commit()
    return row.id
