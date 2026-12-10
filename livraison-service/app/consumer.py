"""Consommateur Kafka du service Livraison : lit les événements « commande créée »."""
import asyncio
import logging
import os

from aiokafka import AIOKafkaConsumer
from opentelemetry import trace
from opentelemetry.trace import SpanKind
from pydantic import ValidationError

from app.schemas import OrderCreatedEvent
from app.store import DeliveryStore
from app.telemetry import context_from_headers

log = logging.getLogger("livraison.consumer")

TOPIC = "commandes.creees"
GROUP_ID = "livraison-group"
BOOTSTRAP_SERVERS = os.getenv("KAFKA_BOOTSTRAP_SERVERS", "localhost:9092")


def handle_message(raw: bytes, store: DeliveryStore) -> None:
    """Traite un message du topic. Appelée une fois par message reçu."""
    try:
        event = OrderCreatedEvent.model_validate_json(raw)
    except ValidationError:
        log.warning("Message illisible ignoré")
        return

    if store.already_processed(event.message_id):
        log.info("Doublon ignoré")
        return

    delivery = store.plan(event)
    store.mark_processed(event.message_id)
    log.info(
        "Livraison planifiée : commande %s, livreur %s, trajet %s min",
        delivery.order_id, delivery.courier, delivery.travel_minutes,
    )


async def run_consumer(store: DeliveryStore) -> None:
    """Boucle de consommation, exécutée en tâche de fond tant que l'application tourne.

    Si Kafka n'est pas joignable, on réessaie toutes les 5 secondes au lieu de faire tomber le service.
    """
    while True:
        consumer = AIOKafkaConsumer(
            TOPIC,
            bootstrap_servers=BOOTSTRAP_SERVERS,
            group_id=GROUP_ID,
            auto_offset_reset="earliest",   # un nouveau groupe lit tout l'historique du topic
        )
        try:
            await consumer.start()
            log.info("Consommateur connecté à %s, groupe %s", BOOTSTRAP_SERVERS, GROUP_ID)
            # TP5 : reprend la trace de Commande à partir des en-têtes du message (traceparent)
            tracer = trace.get_tracer("livraison.consumer")
            async for message in consumer:
                try:
                    with tracer.start_as_current_span("commandes.creees process", kind=SpanKind.CONSUMER,
                                                      context=context_from_headers(message.headers)):
                        handle_message(message.value, store)
                except Exception:
                    # Un message qui provoque une erreur ne doit pas bloquer tous les suivants
                    log.exception("Erreur au traitement du message (offset %s)", message.offset)
        except asyncio.CancelledError:
            raise
        except Exception as exc:
            log.warning("Kafka indisponible (%s), nouvel essai dans 5 s", exc)
            await asyncio.sleep(5)
        finally:
            try:
                await consumer.stop()
            except Exception:
                pass
