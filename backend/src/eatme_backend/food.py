from datetime import date, datetime
from enum import StrEnum
from uuid import UUID, uuid4

from pydantic import BaseModel, ConfigDict, field_validator
from sqlalchemy import DateTime, String
from sqlalchemy.orm import Mapped, mapped_column

from eatme_backend.db import Base


class StorageLocation(StrEnum):
    FRIDGE = "fridge"
    FREEZER = "freezer"
    PANTRY = "pantry"
    OTHER = "other"


class FoodCategory(StrEnum):
    POULTRY = "poultry"
    RED_MEAT = "red_meat"
    PROCESSED_MEAT = "processed_meat"
    FISH = "fish"
    SHELLFISH = "shellfish"
    PORK = "pork"
    EGGS = "eggs"
    DAIRY = "dairy"
    FRUIT_VEGETABLES = "fruit_vegetables"
    PREPARED_FOOD = "prepared_food"
    OTHER = "other"


class FoodInput(BaseModel):
    model_config = ConfigDict(extra="forbid")

    name: str
    expiry_date: date
    quantity: str | None = None
    is_opened: bool | None = None
    storage_location: StorageLocation | None = None
    category: FoodCategory | None = None

    @field_validator("name")
    @classmethod
    def validate_name(cls, value: str) -> str:
        value = value.strip()
        if not value:
            raise ValueError("Name must contain non-whitespace characters")
        return value

    @field_validator("quantity")
    @classmethod
    def normalize_quantity(cls, value: str | None) -> str | None:
        return value.strip() or None if value is not None else None


class FoodOutput(FoodInput):
    model_config = ConfigDict(from_attributes=True)

    id: UUID
    consumed_at: datetime | None


class Food(Base):
    __tablename__ = "food"

    id: Mapped[UUID] = mapped_column(primary_key=True, default=uuid4)
    name: Mapped[str]
    normalized_name: Mapped[str] = mapped_column(index=True)
    expiry_date: Mapped[date] = mapped_column(index=True)
    quantity: Mapped[str | None]
    is_opened: Mapped[bool | None]
    storage_location: Mapped[str | None] = mapped_column(String)
    category: Mapped[str | None] = mapped_column(String)
    consumed_at: Mapped[datetime | None] = mapped_column(DateTime(timezone=True))
