from functools import lru_cache

from pydantic import PostgresDsn
from pydantic_settings import BaseSettings, SettingsConfigDict
from sqlalchemy import create_engine
from sqlalchemy.orm import DeclarativeBase, Session


class DatabaseSettings(BaseSettings):
    model_config = SettingsConfigDict(env_prefix="EATME_")
    database_url: PostgresDsn


class Base(DeclarativeBase):
    """Base metadata for inventory models."""


@lru_cache
def get_engine():
    return create_engine(str(DatabaseSettings().database_url), pool_pre_ping=True)


def get_session():
    """Commit each successful request or roll it back on failure."""
    with Session(get_engine()) as session, session.begin():
        yield session
