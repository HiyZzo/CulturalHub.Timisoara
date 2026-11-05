from typing import Optional
from pydantic import BaseModel, Field


class EventSchema(BaseModel):
    title: str = Field(..., description="Titlul evenimentului")
    description: Optional[str] = Field(None, description="Descrierea detaliată")
    location_name: str = Field(..., description="Ex: Muzeul de Artă Timișoara, FABER, etc.")
    start_date: Optional[str] = Field(None, description="Data sau ora de început")
    category: Optional[str] = Field("General", description="Ex: Teatru, Concert, Expoziție")
    source_url: str = Field(..., description="Link-ul sursă de unde provine")
    image_url: Optional[str] = Field(None, description="Imaginea reprezentativă")