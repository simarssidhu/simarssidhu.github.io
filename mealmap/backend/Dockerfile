FROM python:3.12-slim

ENV PYTHONDONTWRITEBYTECODE=1 \
    PYTHONUNBUFFERED=1

WORKDIR /app

COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt

COPY app ./app
COPY seed_data.py .
COPY migrations ./migrations

RUN useradd --create-home mealmap && chown -R mealmap:mealmap /app
USER mealmap

EXPOSE 8000
# Hosts such as Render/Railway/Fly inject $PORT.
CMD ["sh", "-c", "uvicorn app.main:app --host 0.0.0.0 --port ${PORT:-8000}"]
