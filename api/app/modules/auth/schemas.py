from typing import Annotated, Literal

from pydantic import AfterValidator, BaseModel, ConfigDict, EmailStr, Field

UserRole = Literal["cliente", "contador"]


def require_password_content(value: str) -> str:
    if not value.strip():
        raise ValueError("La contraseña debe contener algún carácter distinto de un espacio")
    return value


Password = Annotated[str, AfterValidator(require_password_content)]


class RegisterRequest(BaseModel):
    name: str = Field(min_length=2, max_length=120)
    email: EmailStr
    password: Password = Field(min_length=8, max_length=128)
    role: UserRole


class LoginRequest(BaseModel):
    email: EmailStr
    password: Password = Field(min_length=1, max_length=128)


class AuthUserSummary(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    id: int
    name: str
    email: str
    role: str


class TokenResponse(BaseModel):
    access_token: str
    token_type: str = "bearer"
    user: AuthUserSummary
