from fastapi import HTTPException
from sqlalchemy.orm import Session

from app.modules.devices import repository
from app.modules.devices.schemas import DeviceRequest


def register(db: Session, user_id: int, payload: DeviceRequest) -> int:
    return repository.register(db, user_id, payload.fcm_token, payload.platform)


def remove(db: Session, device_id: int, user_id: int) -> None:
    if not repository.remove(db, device_id, user_id):
        raise HTTPException(404, "Dispositivo no encontrado")
