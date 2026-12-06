from typing import Annotated, Literal
from pydantic import BaseModel, StringConstraints


class DeviceRequest(BaseModel):
    fcm_token: Annotated[str, StringConstraints(strip_whitespace=True, min_length=1, max_length=512)]
    platform: Literal["android"]
