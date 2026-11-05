from fastapi import FastAPI
from scraper import scrape_mock_events

app = FastAPI(
    title="Cultural Hub Timișoara - Scraper API",
    description="Microserviciu de colectare și procesare a datelor despre evenimente din Timișoara",
    version="1.0.0"
)


@app.get("/")
def home():
    return {"message": "Engine-ul de Scraping pentru Timișoara este activ!"}


@app.get("/api/events/scrape")
def trigger_scrape():
    events = scrape_mock_events()
    return {
        "status": "success",
        "total_events": len(events),
        "data": events
    }