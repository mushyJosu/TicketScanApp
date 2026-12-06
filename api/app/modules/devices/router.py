from fastapi import APIRouter, Depends, HTTPException, Response
from sqlalchemy.orm import Session

from app.core.database import get_db
from app.core.deps import get_current_user
from app.modules.devices.repository import remove
from app.modules.devices.schemas import DeviceRequest
from app.modules.devices.service import register
from app.modules.users.models import User

router = APIRouter(prefix="/devices", tags=["Dispositivos"])


@router.post("", status_code=201)
def register_device(payload: DeviceRequest, user: User = Depends(get_current_user), db: Session = Depends(get_db)):
    return {"id": register(db, user.id, payload)}


@router.delete("/{device_id}", status_code=204)
def remove_device(device_id: int, user: User = Depends(get_current_user), db: Session = Depends(get_db)):
    if not remove(db, device_id, user.id):
        raise HTTPException(404, "Dispositivo no encontrado")
    return Response(status_code=204)
