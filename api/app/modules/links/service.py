from fastapi import HTTPException
from sqlalchemy.orm import Session

from app.modules.links.models import Link
from app.modules.links import repository
from app.modules.links.schemas import LinkResponse
from app.modules.users.models import User
from app.modules.users.repository import UserRepository


def response(link: Link, user: User) -> LinkResponse:
    return LinkResponse(id=link.id, name=user.name, email=user.email, status=link.status)


def invite(db: Session, accountant: int, email: str) -> tuple[Link, User]:
    client = UserRepository(db).get_by_email(email)
    if client is None or client.role != "cliente":
        raise HTTPException(404, "Cliente no encontrado")
    link = repository.create_invitation(db, accountant, client.id)
    if link is None:
        raise HTTPException(409, "Ya hay una invitación o un vínculo activo")
    return link, client


def transition(db: Session, link_id: int, client: int, expected: str, status: str) -> Link:
    link = repository.transition(db, link_id, client, expected, status)
    if link is None:
        raise HTTPException(404, "Vínculo no encontrado")
    return link


def pending(db: Session, client: int) -> list[LinkResponse]:
    return [response(link, accountant) for link, accountant in repository.pending(db, client)]


def clients(db: Session, accountant: int) -> list[LinkResponse]:
    return [
        LinkResponse(id=client.id, name=client.name, email=client.email, status=link.status)
        for link, client in repository.active(db, accountant)
    ]


def accountants(db: Session, client: int) -> list[LinkResponse]:
    return [response(link, accountant) for link, accountant in repository.accountants(db, client)]


def require_active_link(db: Session, accountant: int, client: int) -> Link:
    link = repository.by_pair(db, accountant, client)
    if link is None or link.status != "active":
        raise HTTPException(403, "El contador no tiene un vínculo activo con este cliente")
    return link
