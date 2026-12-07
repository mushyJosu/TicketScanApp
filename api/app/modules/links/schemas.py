from pydantic import BaseModel, EmailStr


class InvitationRequest(BaseModel):
    client_email: EmailStr


class LinkResponse(BaseModel):
    id: int
    name: str
    email: str
    status: str
