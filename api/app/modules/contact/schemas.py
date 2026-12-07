from pydantic import BaseModel, EmailStr
from pydantic.types import StringConstraints
from typing import Annotated


class ContactRequest(BaseModel):
    name: Annotated[str, StringConstraints(strip_whitespace=True, min_length=2, max_length=120)]
    email: EmailStr
    message: Annotated[str, StringConstraints(strip_whitespace=True, min_length=1, max_length=4000)]
