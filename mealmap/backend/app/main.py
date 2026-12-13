from contextlib import asynccontextmanager

from fastapi import Depends, FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from sqlalchemy import text
from sqlalchemy.orm import Session

from app.config import settings
from app.database import Base, SessionLocal, engine, get_db
from app.routers import basket, cookbook, fridge, recipes, schedule
from seed_data import seed_database


@asynccontextmanager
async def lifespan(_app: FastAPI):
    # Local dev convenience only. In production the schema comes from
    # migrations/ and demo data must never be seeded into a real database.
    if settings.should_auto_create_tables:
        Base.metadata.create_all(bind=engine)
    if settings.should_seed_demo_data:
        with SessionLocal() as db:
            seed_database(db)
    yield


app = FastAPI(
    title="MealMap API",
    version="0.2.0",
    description="Canadian meal-planning, fridge inventory, social recipe capture, and commute grocery optimization.",
    lifespan=lifespan,
)

_origins = settings.cors_origin_list
app.add_middleware(
    CORSMiddleware,
    allow_origins=_origins,
    # Credentialed CORS cannot be combined with a wildcard origin.
    allow_credentials=_origins != ["*"],
    allow_methods=["GET", "POST", "PATCH", "DELETE", "OPTIONS"],
    allow_headers=["Authorization", "Content-Type"],
)

app.include_router(fridge.router)
app.include_router(recipes.router)
app.include_router(cookbook.router)
app.include_router(schedule.router)
app.include_router(basket.router)


@app.get("/health")
def health_check() -> dict:
    """Liveness: the process is up. Does not touch the database."""
    return {"status": "ok", "environment": settings.environment}


@app.get("/ready")
def readiness_check(db: Session = Depends(get_db)) -> dict:
    """Readiness: the database answers. Use this for deploy health checks."""
    try:
        db.execute(text("SELECT 1"))
    except Exception as exc:  # pragma: no cover - exercised only on DB outage
        raise HTTPException(status_code=503, detail="database unavailable") from exc
    return {"status": "ready"}
