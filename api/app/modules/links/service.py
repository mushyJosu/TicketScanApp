from datetime import datetime, timezone

from fastapi import HTTPException
from sqlalchemy import update
from sqlalchemy.exc import IntegrityError
from sqlalchemy.orm import Session

from app.modules.links.models import Link
from app.modules.links.repository import by_pair
from app.modules.links.schemas import LinkResponse
from app.modules.users.models import User
from app.modules.users.repository import UserRepository


def response(link: Link, user: User) -> LinkResponse:
    return LinkResponse(id=link.id, name=user.name, email=user.email, status=link.status)


def invite(db: Session, accountant: int, email: str) -> tuple[Link, User]:
    client = UserRepository(db).get_by_email(email)
    if client is None or client.role != "cliente":
        raise HTTPException(404, "Cliente no encontrado")
    link = by_pair(db, accountant, client.id)
    if link is None:
        link = Link(accountant_id=accountant, client_id=client.id)
        db.add(link)
    else:
        result = db.execute(update(Link).where(Link.id == link.id, Link.status.in_(("rejected", "revoked")))
                            .values(status="pending", responded_at=None, created_at=datetime.now(timezone.utc)))
        if not result.rowcount:
            raise HTTPException(409, "Ya hay una invitación o un vínculo activo")
    try:
        db.commit()
    except IntegrityError:
        db.rollback()
        raise HTTPException(409, "Ya hay una invitación o un vínculo activo") from None
    return link, client


def transition(db: Session, link_id: int, client: int, expected: str, status: str) -> Link:
    result = db.execute(update(Link).where(Link.id == link_id, Link.client_id == client, Link.status == expected)
                        .values(status=status, responded_at=datetime.now(timezone.utc)))
    if not result.rowcount:
        raise HTTPException(404, "Vínculo no encontrado")
    db.commit()
    return db.get(Link, link_id)


def require_active_link(db: Session, accountant: int, client: int) -> Link:
    link = by_pair(db, accountant, client)
    if link is None or link.status != "active":
        raise HTTPException(403, "El contador no tiene un vínculo activo con este cliente")
    return link
