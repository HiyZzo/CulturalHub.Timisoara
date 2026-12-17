import json
import os
import re
from datetime import datetime
from pathlib import Path
from typing import Optional

from dotenv import load_dotenv

load_dotenv(Path(__file__).parent / ".env")
API_BASE_URL = os.getenv("CULTURALHUB_API_URL", "http://localhost:8081")
import requests
from bs4 import BeautifulSoup
from pydantic import BaseModel, Field, ValidationError

URL = "https://visit-timisoara.com/evenimente/"
API_BASE_URL = os.getenv("CULTURALHUB_API_URL", "http://localhost:8081")
HEADERS = {
    "User-Agent": (
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) "
        "AppleWebKit/537.36 (KHTML, like Gecko) "
        "Chrome/120.0.0.0 Safari/537.36"
    )
}


class EventSchema(BaseModel):
    title: str = Field(..., min_length=3, max_length=100)
    category: str = Field(..., min_length=1)
    location: str = Field(..., min_length=1)
    date: datetime
    description: Optional[str] = None
    organizer: Optional[str] = None
    imageUrl: Optional[str] = None
    isFree: Optional[bool] = None
    externalTicketUrl: Optional[str] = None


def clean_text(text: str) -> str:
    """Elimină spațiile duble, tab-urile și newline-urile."""
    return " ".join(text.split())


def clean_category(raw_category: str) -> str:
    """Scoate badge-uri de tip '+1' și păstrează prima categorie."""
    without_badges = re.sub(r"\+\d+", "", raw_category)
    first_category = without_badges.split(",")[0]
    return clean_text(first_category) or "General"


def parse_event_date(day_str: Optional[str], time_str: Optional[str]) -> Optional[datetime]:
    if not day_str:
        return None
    time_clean = time_str.strip() if time_str else "00:00"
    for fmt in ("%Y-%m-%d %H:%M", "%Y-%m-%d %H:%M:%S", "%Y-%m-%d"):
        try:
            return datetime.strptime(f"{day_str.strip()} {time_clean}".strip(), fmt)
        except ValueError:
            continue
    return None


def scrape_visit_timisoara() -> list[EventSchema]:
    response = requests.get(URL, headers=HEADERS, timeout=15)
    response.raise_for_status()

    soup = BeautifulSoup(response.text, "html.parser")
    cards = soup.select("#vt_ev_lista article.vt-ev--mare")
    print(f"Carduri găsite: {len(cards)}")

    events: list[EventSchema] = []

    for i, card in enumerate(cards, start=1):
        title_el = card.select_one("h3.vt-ev__titlu a")
        title = clean_text(title_el.get_text()) if title_el else ""
        source_url = title_el.get("href") if title_el else None

        location_el = card.select_one("li.vt-ev__unde a")
        location = clean_text(location_el.get_text()) if location_el else "Nespecificat"

        event_date = parse_event_date(card.get("data-start"), card.get("data-ora"))

        tip_el = card.select_one("span.vt-ev__tip")
        category = clean_category(tip_el.get_text()) if tip_el else "General"

        img_el = card.select_one("img.vt-ev__img")
        image_url = (
                img_el.get("data-src")
                or img_el.get("data-lazy-src")
                or img_el.get("src")
        ) if img_el else None
        if image_url and image_url.startswith("data:image/"):
            image_url = None

        try:
            event = EventSchema(
                title=title,
                category=category,
                location=location,
                date=event_date,
                imageUrl=image_url,
                externalTicketUrl=source_url,
                organizer="Visit Timișoara",
            )
            events.append(event)
        except ValidationError as e:
            print(f"[SKIP] Card #{i} ('{title}') invalid: {e.errors()[0]['msg']}")

    return events


def get_admin_token(email: str, password: str) -> str:
    login_url = f"{API_BASE_URL}/api/auth/login"
    response = requests.post(
        login_url,
        json={"email": email, "password": password},
        timeout=15,
    )
    response.raise_for_status()
    data = response.json()
    if data.get("role") != "ROLE_ADMIN":
        raise PermissionError(
            f"Contul {email} nu are rolul ROLE_ADMIN (rol actual: {data.get('role')})."
        )
    return data["token"]


def push_events_to_api(events: list[EventSchema], token: str) -> None:
    events_url = f"{API_BASE_URL}/api/events"
    headers = {
        "Authorization": f"Bearer {token}",
        "Content-Type": "application/json",
    }

    now = datetime.now()
    created = 0
    skipped = 0
    failed = 0

    for ev in events:
        if ev.date < now:
            print(f"[SKIP trecut] {ev.title} ({ev.date.isoformat()})")
            skipped += 1
            continue

        payload = ev.model_dump(mode="json")
        resp = requests.post(events_url, json=payload, headers=headers, timeout=15)

        if resp.status_code == 201:
            print(f"[OK 201] {ev.title}")
            created += 1
        elif resp.status_code == 409:
            print(f"[SKIP duplicat] {ev.title}")
            skipped += 1
        else:
            print(f"[ERR {resp.status_code}] {ev.title} -> {resp.text}")
            failed += 1

    print(f"\nRezumat API: {created} create, {skipped} sărite, {failed} erori.")


if __name__ == "__main__":
    scraped_events = scrape_visit_timisoara()
    print(f"\nEvenimente valide: {len(scraped_events)}")
    print("-" * 50)
    for ev in scraped_events:
        print(f"- {ev.title} | {ev.category} | {ev.location} | {ev.date.isoformat()}")

    output_path = Path(__file__).parent / "events.json"
    with output_path.open("w", encoding="utf-8") as f:
        json.dump(
            [ev.model_dump(mode="json") for ev in scraped_events],
            f,
            ensure_ascii=False,
            indent=2,
        )
    print(f"\nSalvat în: {output_path}")

    admin_email = os.getenv("ADMIN_EMAIL")
    admin_password = os.getenv("ADMIN_PASSWORD")

    if admin_email and admin_password:
        try:
            jwt_token = get_admin_token(admin_email, admin_password)
            push_events_to_api(scraped_events, jwt_token)
        except Exception as e:
            print(f"\n[EROARE API] {e}")
    else:
        print("\n[INFO] Setează ADMIN_EMAIL și ADMIN_PASSWORD pentru a trimite evenimentele către API.")