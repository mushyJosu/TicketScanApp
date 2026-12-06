from sqlalchemy.orm import Session

from app.modules.users.models import User


class UserRepository:
    """Acceso a datos para la tabla users."""

    def __init__(self, db: Session) -> None:
        self.db = db

    def get_by_id(self, user_id: int) -> User | None:
        return self.db.query(User).filter(User.id == user_id).first()

    def get_by_email(self, email: str) -> User | None:
        normalized = email.strip().lower()
        return self.db.query(User).filter(User.email == normalized).first()

    def create(self, name: str, email: str, password_hash: str, role: str) -> User:
        user = User(
            name=name.strip(),
            email=email.strip().lower(),
            password_hash=password_hash,
            role=role,
        )
        self.db.add(user)
        self.db.commit()
        self.db.refresh(user)
        return user
