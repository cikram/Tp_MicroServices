"""Règle métier : durée et frais de livraison. Fonctions pures, sans dépendance à FastAPI ni à Kafka."""

# Durée du trajet, en minutes, selon la ville (dernier élément de l'adresse, après la virgule)
TRAVEL_MINUTES_BY_CITY = {"rabat": 15, "salé": 20, "sale": 20, "casablanca": 35}
DEFAULT_TRAVEL_MINUTES = 25


def city_of(delivery_address: str | None) -> str:
    """'12 avenue Mohammed V, Rabat' -> 'rabat'."""
    if not delivery_address:
        return ""
    return delivery_address.split(",")[-1].strip().lower()


def travel_minutes(delivery_address: str | None) -> int:
    return TRAVEL_MINUTES_BY_CITY.get(city_of(delivery_address), DEFAULT_TRAVEL_MINUTES)


def estimate(delivery_address: str | None, item_count: int) -> tuple[int, int]:
    """Renvoie (durée totale en minutes, frais de livraison en DH).

    Préparation : 10 minutes + 2 minutes par article. Frais : 10 DH jusqu'à 20 minutes de trajet, 15 DH au-delà.
    """
    travel = travel_minutes(delivery_address)
    preparation = 10 + 2 * item_count
    fee = 10 if travel <= 20 else 15
    return preparation + travel, fee
