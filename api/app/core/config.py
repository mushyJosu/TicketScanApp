from pathlib import Path

from pydantic import Field, field_validator
from pydantic_settings import BaseSettings, SettingsConfigDict


API_DIR = Path(__file__).resolve().parents[2]
PROJECT_DIR = API_DIR.parent


class Settings(BaseSettings):
    """Configuración de entorno para TicketScanApp API."""

    model_config = SettingsConfigDict(
        env_file=(PROJECT_DIR / ".env", PROJECT_DIR / ".env.local", API_DIR / ".env"),
        env_file_encoding="utf-8",
        extra="ignore",
    )

    database_url: str = "sqlite:///./ticketscan_dev.db"
    jwt_secret: str = Field(min_length=32)
    firebase_service_account_json: str | None = None
    jwt_algorithm: str = "HS256"
    access_token_expire_minutes: int = 60 * 24 * 7

    @field_validator("database_url")
    @classmethod
    def use_psycopg_for_postgresql(cls, url: str) -> str:
        if url.startswith("postgresql://"):
            return "postgresql+psycopg://" + url.removeprefix("postgresql://")
        return url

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
