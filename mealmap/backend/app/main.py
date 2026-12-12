from contextlib import asynccontextmanager

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware

from app.database import Base, SessionLocal, engine
from app.routers import basket, cookbook, fridge, recipes, schedule
from seed_data import seed_database


@asynccontextmanager
async def lifespan(_app: FastAPI):
    Base.metadata.create_all(bind=engine)
    with SessionLocal() as db:
        seed_database(db)
    yield


app = FastAPI(
    title="MealMap API",
    version="0.1.0",
    description="Canadian meal-planning, fridge inventory, social recipe capture, and commute grocery optimization.",
    lifespan=lifespan,
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

app.include_router(fridge.router)
app.include_router(recipes.router)
app.include_router(cookbook.router)
app.include_router(schedule.router)
app.include_router(basket.router)


@app.get("/health")
def health_check() -> dict:
    return {"status": "ok"}
