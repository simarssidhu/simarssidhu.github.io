from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    """Runtime configuration, supplied by environment variables in production.

    Local development defaults to a SQLite file with demo seed data so the
    prototype runs with zero setup. Production must set ENVIRONMENT=production
    and a PostgreSQL DATABASE_URL; demo seeding and automatic table creation
    then stay off unless explicitly enabled.
    """

    environment: str = "development"
    database_url: str = "sqlite:///./mealmap.db"
    # Comma-separated list, e.g. "https://app.example.com,https://admin.example.com".
    # "*" is only appropriate for local development.
    cors_origins: str = "*"
    seed_demo_data: bool | None = None
    auto_create_tables: bool | None = None
    split_threshold_cad: float = 5.00
    # Postal code used for Flipp flyer-price sync (FLIPP_POSTAL_CODE).
    flipp_postal_code: str = "L7A 0N5"
    pack_rounding_tolerance: float = 0.90

    model_config = SettingsConfigDict(env_file=".env", extra="ignore")

    @property
    def is_production(self) -> bool:
        return self.environment.strip().lower() in ("production", "prod")

    @property
    def cors_origin_list(self) -> list[str]:
        origins = [o.strip() for o in self.cors_origins.split(",") if o.strip()]
        return origins or ["*"]

    @property
    def should_seed_demo_data(self) -> bool:
        if self.seed_demo_data is not None:
            return self.seed_demo_data
        return not self.is_production

    @property
    def should_auto_create_tables(self) -> bool:
        if self.auto_create_tables is not None:
            return self.auto_create_tables
        return not self.is_production


settings = Settings()
