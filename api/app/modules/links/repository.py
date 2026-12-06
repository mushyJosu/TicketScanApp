from sqlalchemy import select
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
