from app.modules.users.models import User
from app.modules.users.repository import UserRepository


class UserService:
    """Lógica de negocio del módulo users."""

    def __init__(self, repository: UserRepository) -> None:
        self.repository = repository

    def get_profile(self, user: User) -> User:
        return user
