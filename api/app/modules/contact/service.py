from sqlalchemy.orm import Session

from app.modules.contact.models import ContactMessage
from app.modules.contact.repository import save
from app.modules.contact.schemas import ContactRequest


def send(db: Session, user_id: int, payload: ContactRequest) -> int:
    return save(db, ContactMessage(user_id=user_id, **payload.model_dump()))
