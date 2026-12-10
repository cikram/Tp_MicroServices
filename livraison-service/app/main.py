"""Service Livraison de LivrEat (Python / FastAPI), port 8083."""
import asyncio
import logging
from contextlib import asynccontextmanager

from fastapi import FastAPI, HTTPException

from app.consumer import run_consumer
from app.estimation import estimate
from app.schemas import DeliveryResponse, EstimationRequest, EstimationResponse
from app.store import DeliveryStore

logging.basicConfig(level=logging.INFO, format="%(asctime)s %(levelname)s %(name)s : %(message)s")

# Partie 5 : passer à True pour que le service consomme le topic « commandes.creees »
KAFKA_ENABLED = True

store = DeliveryStore()


@asynccontextmanager
async def lifespan(app: FastAPI):
    # Démarrage : lancer le consommateur Kafka en tâche de fond
    task = asyncio.create_task(run_consumer(store)) if KAFKA_ENABLED else None
    yield
    # Arrêt : stopper proprement la tâche
    if task:
        task.cancel()
        try:
            await task
        except asyncio.CancelledError:
            pass


app = FastAPI(title="LivrEat - service Livraison", version="0.1.0", lifespan=lifespan)


@app.get("/health")
def health() -> dict:
    return {"status": "UP"}


# Partie 3 : estimation de livraison
@app.post("/api/v1/estimations", response_model=EstimationResponse)
def create_estimation(request: EstimationRequest) -> EstimationResponse:
    minutes, fee = estimate(request.delivery_address, request.item_count)
    return EstimationResponse(estimated_minutes=minutes, delivery_fee=fee)


# Partie 4 : livraison planifiée pour une commande
@app.get("/api/v1/livraisons/{order_id}", response_model=DeliveryResponse)
def get_delivery(order_id: int) -> DeliveryResponse:
    delivery = store.get(order_id)
    if delivery is None:
        raise HTTPException(status_code=404, detail=f"Aucune livraison planifiée pour la commande {order_id}")
    return delivery
