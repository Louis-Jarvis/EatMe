from pydantic import PostgresDsn
from pydantic_settings import BaseSettings, SettingsConfigDict
from sqlalchemy.orm import DeclarativeBase


class DatabaseSettings(BaseSettings):
    model_config = SettingsConfigDict(env_prefix="EATME_")

    database_url: PostgresDsn


class Base(DeclarativeBase):
    """Base metadata for future inventory models."""
