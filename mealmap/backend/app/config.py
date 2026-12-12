from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    database_url: str = "sqlite:///./mealmap.db"
    split_threshold_cad: float = 5.00
    pack_rounding_tolerance: float = 0.90

    model_config = SettingsConfigDict(env_file=".env", extra="ignore")


settings = Settings()
