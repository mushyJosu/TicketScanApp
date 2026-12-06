from fastapi import APIRouter, Depends
from sqlalchemy.orm import Session

from app.core.database import get_db
from app.core.deps import get_current_user
from app.modules.contact.schemas import ContactRequest
from app.modules.contact.service import send
from app.modules.users.models import User

router = APIRouter(tags=["Contacto"])


@router.post("/contact", status_code=201)
def contact(payload: ContactRequest, user: User = Depends(get_current_user), db: Session = Depends(get_db)):
    return {"id": send(db, user.id, payload)}
