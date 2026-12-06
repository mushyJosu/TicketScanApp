from sqlalchemy.exc import IntegrityError
from sqlalchemy.orm import Session

from app.modules.devices.models import Device
from app.modules.devices.repository import by_token
from app.modules.devices.schemas import DeviceRequest


def register(db: Session, user_id: int, payload: DeviceRequest) -> int:
    row = by_token(db, payload.fcm_token)
    if row is None:
        row = Device(fcm_token=payload.fcm_token, platform=payload.platform, user_id=user_id)
        db.add(row)
    else:
        row.user_id = user_id
        row.platform = payload.platform
    try:
        db.commit()
    except IntegrityError:
        db.rollback()
        row = by_token(db, payload.fcm_token)
        if row is None:
            raise
        row.user_id = user_id
        row.platform = payload.platform
        db.commit()
    return row.id
