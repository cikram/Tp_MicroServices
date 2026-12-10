"""Stockage en mémoire des livraisons planifiées et des événements déjà traités."""
from datetime import datetime, timezone

from app.estimation import travel_minutes
from app.schemas import DeliveryResponse, OrderCreatedEvent

COURIERS = ["Karim", "Nadia", "Omar"]


class DeliveryStore:
    def __init__(self) -> None:
        self._deliveries: dict[int, DeliveryResponse] = {}
        self._processed_ids: set[str] = set()
        self._next_courier = 0

    def already_processed(self, message_id: str) -> bool:
        return message_id in self._processed_ids

    def mark_processed(self, message_id: str) -> None:
        self._processed_ids.add(message_id)

    def plan(self, event: OrderCreatedEvent) -> DeliveryResponse:
        """Planifie la livraison d'une commande et lui affecte un livreur, à tour de rôle."""
        courier = COURIERS[self._next_courier % len(COURIERS)]
        self._next_courier += 1
        delivery = DeliveryResponse(
            order_id=event.order_id,
            customer_name=event.customer_name,
            delivery_address=event.delivery_address,
            courier=courier,
            travel_minutes=travel_minutes(event.delivery_address),
            status="PLANIFIEE",
            planned_at=datetime.now(timezone.utc).isoformat(timespec="seconds"),
        )
        self._deliveries[event.order_id] = delivery
        return delivery

    def get(self, order_id: int) -> DeliveryResponse | None:
        return self._deliveries.get(order_id)
