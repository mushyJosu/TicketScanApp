from app.modules.users.models import User
from app.modules.users.schemas import UserResponse


def get_profile(user: User) -> UserResponse:
    return UserResponse.model_validate(user)
