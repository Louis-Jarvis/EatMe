from datetime import UTC, date, datetime
from typing import Annotated
from uuid import UUID

from fastapi import APIRouter, Depends, HTTPException, Query, Response, status
from sqlalchemy import func, select
from sqlalchemy.orm import Session

from eatme_backend.db import get_session
from eatme_backend.food import Food, FoodInput, FoodOutput

router = APIRouter(prefix="/foods", tags=["food"])
Database = Annotated[Session, Depends(get_session)]


def require_food(session: Session, food_id: UUID) -> Food:
    food = session.get(Food, food_id)
    if food is None:
        raise HTTPException(status.HTTP_404_NOT_FOUND, "Food item not found")
    return food


@router.get("", response_model=list[FoodOutput])
def list_food(
    session: Database,
    consumed: bool = False,
    limit: Annotated[int, Query(ge=1, le=500)] = 100,
    offset: Annotated[int, Query(ge=0)] = 0,
):
    predicate = (
        Food.consumed_at.is_not(None) if consumed else Food.consumed_at.is_(None)
    )
    return session.scalars(
        select(Food)
        .where(predicate)
        .order_by(Food.expiry_date, func.lower(Food.name), Food.id)
        .offset(offset)
        .limit(limit)
    ).all()


@router.get("/duplicates", response_model=list[FoodOutput])
def duplicates(name: str, expiry_date: date, session: Database):
    return session.scalars(
        select(Food)
        .where(
            Food.normalized_name == name.strip().casefold(),
            Food.expiry_date == expiry_date,
            Food.consumed_at.is_(None),
        )
        .order_by(Food.id)
    ).all()


@router.get("/groups", response_model=dict[str, list[FoodOutput]])
def groups(today: date, session: Database):
    """Use the caller's local calendar date for expiry boundaries."""
    result = {}
    foods = session.scalars(
        select(Food)
        .where(Food.consumed_at.is_(None))
        .order_by(Food.expiry_date, func.lower(Food.name), Food.id)
    )
    for food in foods:
        days = (food.expiry_date - today).days
        if days < 0:
            group = "expired"
        elif days == 0:
            group = "expiring_today"
        elif days <= 3:
            group = "expiring_soon"
        else:
            group = "fresh"
        result.setdefault(group, []).append(food)
    return result


@router.post("", response_model=FoodOutput, status_code=status.HTTP_201_CREATED)
def create_food(payload: FoodInput, session: Database):
    food = Food(**payload.model_dump(), normalized_name=payload.name.casefold())
    session.add(food)
    session.flush()
    return food


@router.get("/{food_id}", response_model=FoodOutput)
def get_food(food_id: UUID, session: Database):
    return require_food(session, food_id)


@router.put("/{food_id}", response_model=FoodOutput)
def replace_food(food_id: UUID, payload: FoodInput, session: Database):
    food = require_food(session, food_id)
    for key, value in payload.model_dump().items():
        setattr(food, key, value)
    food.normalized_name = payload.name.casefold()
    session.flush()
    return food


@router.post("/{food_id}/consume", response_model=FoodOutput)
def consume_food(food_id: UUID, session: Database):
    food = session.scalar(select(Food).where(Food.id == food_id).with_for_update())
    if food is None:
        raise HTTPException(status.HTTP_404_NOT_FOUND, "Food item not found")
    if food.consumed_at is None:
        food.consumed_at = datetime.now(UTC)
    session.flush()
    return food


@router.post("/{food_id}/restore", response_model=FoodOutput)
def restore_food(food_id: UUID, session: Database):
    food = session.scalar(select(Food).where(Food.id == food_id).with_for_update())
    if food is None:
        raise HTTPException(status.HTTP_404_NOT_FOUND, "Food item not found")
    food.consumed_at = None
    session.flush()
    return food


@router.delete("/{food_id}", status_code=status.HTTP_204_NO_CONTENT)
def delete_food(food_id: UUID, session: Database):
    session.delete(require_food(session, food_id))
    session.flush()
    return Response(status_code=status.HTTP_204_NO_CONTENT)
