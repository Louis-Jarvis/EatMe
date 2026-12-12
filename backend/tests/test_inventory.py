from datetime import date, timedelta

import pytest
from eatme_backend.db import Base
from eatme_backend.food import FoodInput
from eatme_backend.routes import (
    consume_food,
    create_food,
    delete_food,
    duplicates,
    get_food,
    groups,
    list_food,
    replace_food,
    restore_food,
)
from fastapi import HTTPException
from sqlalchemy import create_engine
from sqlalchemy.orm import Session


@pytest.fixture
def session():
    engine = create_engine("sqlite://")
    Base.metadata.create_all(engine)
    with Session(engine) as session, session.begin():
        yield session
    engine.dispose()


def test_inventory_lifecycle_and_duplicate_warning(session):
    payload = FoodInput(name=" Milk ", expiry_date=date(2026, 12, 10), quantity=" ")
    first = create_food(payload, session)
    second = create_food(payload, session)
    assert first.id != second.id
    assert first.quantity is None
    assert len(duplicates(" MILK ", payload.expiry_date, session)) == 2
    consume_food(first.id, session)
    consumed_at = first.consumed_at
    consume_food(first.id, session)
    assert first.consumed_at == consumed_at
    assert list_food(session, False, 100, 0) == [second]
    assert list_food(session, True, 100, 0) == [first]
    restore_food(first.id, session)
    assert first.consumed_at is None
    replace_food(first.id, FoodInput(name="Oat milk", expiry_date=payload.expiry_date), session)
    assert duplicates("milk", payload.expiry_date, session) == [second]
    delete_food(first.id, session)
    with pytest.raises(HTTPException) as error:
        get_food(first.id, session)
    assert error.value.status_code == 404


def test_expiry_boundaries_use_client_date_and_hide_empty_groups(session):
    today = date(2026, 12, 9)
    assert groups(today, session) == {}
    for days in (-1, 0, 1, 3, 4):
        create_food(FoodInput(name=str(days), expiry_date=today + timedelta(days=days)), session)
    result = groups(today, session)
    assert list(result) == ["expired", "expiring_today", "expiring_soon", "fresh"]
    assert [food.name for food in result["expiring_soon"]] == ["1", "3"]


def test_invalid_fields_rejected():
    from pydantic import ValidationError

    for invalid in (
        {"name": " "},
        {"storage_location": "garage"},
        {"category": "invalid"},
        {"unknown": True},
    ):
        values = {"name": "Milk", "expiry_date": "2026-12-10"} | invalid
        with pytest.raises(ValidationError):
            FoodInput(**values)
