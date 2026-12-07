from sqlalchemy.orm import Session

from app.modules.contact.models import ContactMessage


def save(db: Session, contact: ContactMessage) -> int:
    db.add(contact)
    db.commit()
    db.refresh(contact)
    return contact.id
