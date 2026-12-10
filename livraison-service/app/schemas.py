"""Contrats du service Livraison : modèles Pydantic.

Le contrat JSON est en camelCase (comme celui des services Java), alors que le code Python
reste en snake_case : l'alias fait la traduction dans les deux sens.
"""
from pydantic import BaseModel, ConfigDict, Field
from pydantic.alias_generators import to_camel


class CamelModel(BaseModel):
    """Base commune : champs écrits en snake_case en Python, lus et écrits en camelCase en JSON."""
    model_config = ConfigDict(alias_generator=to_camel, populate_by_name=True)


# --- Partie 3 : estimation de livraison (appel synchrone de Commande) ---------------------------

class EstimationRequest(CamelModel):
    delivery_address: str = Field(min_length=5)
    item_count: int = Field(ge=1)


class EstimationResponse(CamelModel):
    estimated_minutes: int
    delivery_fee: int


# --- Partie 4 : consultation d'une livraison planifiée (fourni) -----------------------------------

class DeliveryResponse(CamelModel):
    order_id: int
    customer_name: str
    delivery_address: str | None
    courier: str
    travel_minutes: int
    status: str
    planned_at: str


# --- Partie 5 : événement lu dans Kafka --------------------------------------------------------

class OrderCreatedEvent(CamelModel):
    """L'événement tel que CE service le lit : seuls les champs utiles, les autres sont ignorés."""
    message_id: str
    order_id: int
    customer_name: str
    delivery_address: str | None = None
