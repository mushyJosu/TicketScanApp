from pydantic import Field, field_validator
from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    """Configuración de entorno para TicketScanApp API."""

    model_config = SettingsConfigDict(
        env_file=".env",
        env_file_encoding="utf-8",
        extra="ignore",
    )

    database_url: str = "sqlite:///./ticketscan_dev.db"
    jwt_secret: str = Field(min_length=32)
    firebase_service_account_json: str | None = None
    jwt_algorithm: str = "HS256"
    access_token_expire_minutes: int = 60 * 24 * 7

    @field_validator("jwt_secret")
    @classmethod
    def reject_placeholder_secret(cls, secret: str) -> str:
        value = secret.strip()
        if not value or value in {
            "dev-secret-change-in-production",
            "cambia-este-secreto-por-uno-largo-y-aleatorio",
        }:
            raise ValueError("JWT_SECRET debe ser una clave propia")
        return secret


settings = Settings()
