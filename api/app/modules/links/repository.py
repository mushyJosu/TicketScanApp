from datetime import datetime, timezone

from sqlalchemy import select, update
from sqlalchemy.exc import IntegrityError
from sqlalchemy.orm import Session

from app.modules.links.models import Link
from app.modules.users.models import User


def by_pair(db: Session, accountant: int, client: int):
    return db.scalar(select(Link).where(Link.accountant_id == accountant, Link.client_id == client))


def pending(db: Session, client: int):
    return db.execute(select(Link, User).join(User, Link.accountant_id == User.id)
                      .where(Link.client_id == client, Link.status == "pending").order_by(Link.id)).all()


def active(db: Session, accountant: int):
    return db.execute(select(Link, User).join(User, Link.client_id == User.id)
                      .where(Link.accountant_id == accountant, Link.status == "active").order_by(User.name)).all()


def accountants(db: Session, client: int):
    return db.execute(select(Link, User).join(User, Link.accountant_id == User.id)
                      .where(Link.client_id == client, Link.status == "active").order_by(User.name)).all()


def create_invitation(db: Session, accountant: int, client_id: int) -> Link | None:
    link = by_pair(db, accountant, client_id)
    if link is None:
        link = Link(accountant_id=accountant, client_id=client_id)
        db.add(link)
    else:
        result = db.execute(update(Link).where(Link.id == link.id, Link.status.in_(("rejected", "revoked")))
                            .values(status="pending", responded_at=None, created_at=datetime.now(timezone.utc)))
        if not result.rowcount:
            return None
    try:
        db.commit()
    except IntegrityError:
        db.rollback()
        return None
    return link


def transition(db: Session, link_id: int, client: int, expected: str, status: str) -> Link | None:
    result = db.execute(update(Link).where(Link.id == link_id, Link.client_id == client, Link.status == expected)
                        .values(status=status, responded_at=datetime.now(timezone.utc)))
    if not result.rowcount:
        return None
    db.commit()
    return db.get(Link, link_id)
