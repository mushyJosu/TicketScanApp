from fastapi import APIRouter, Depends

from app.core.deps import get_current_user
from app.modules.users.models import User
from app.modules.users.schemas import UserResponse
from app.modules.users.service import get_profile

router = APIRouter(prefix="/users", tags=["Users"])


@router.get("/me", response_model=UserResponse)
def get_me(current_user: User = Depends(get_current_user)) -> UserResponse:
    """Devuelve el perfil del usuario autenticado."""
    return get_profile(current_user)
