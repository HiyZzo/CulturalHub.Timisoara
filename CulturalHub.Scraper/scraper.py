import requests
from bs4 import BeautifulSoup
from models import EventSchema


def scrape_mock_events():
    """
    Simulare de scraping. Ulterior vom înlocui datele mock cu apeluri
    HTTP reale (requests + BeautifulSoup) către site-urile din Timișoara.
    """
    events = []

    mock_data = [
        {
            "title": "Concert Simfonic la Filarmonica Banatul",
            "description": "Un spectacol de excepție susținut de orchestra Filarmonicii Banatul din Timișoara.",
            "location_name": "Filarmonica Banatul Timișoara",
            "start_date": "2026-11-15 19:00",
            "category": "Muzică",
            "source_url": "https://filarmonica-banatul.ro/evenimente",
            "image_url": "https://filarmonica-banatul.ro/images/concert.jpg"
        },
        {
            "title": "Atelier de Creație & Expoziție la FABER",
            "description": "Expoziție de artă contemporană și design comunitar.",
            "location_name": "FABER Timișoara",
            "start_date": "2026-11-20 18:00",
            "category": "Expoziție",
            "source_url": "https://faber.ro/evenimente",
            "image_url": "https://faber.ro/images/expo.jpg"
        }
    ]

    for item in mock_data:
        event = EventSchema(**item)
        events.append(event)

    return events