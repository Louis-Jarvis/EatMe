from importlib.metadata import version
from typing import Literal

from fastapi import FastAPI
from pydantic import BaseModel

app = FastAPI(title="EatMe API", version=version("eatme-backend"))


class HealthResponse(BaseModel):
    status: Literal["ok"] = "ok"


@app.get("/health", tags=["operations"])
def health() -> HealthResponse:
    return HealthResponse()
