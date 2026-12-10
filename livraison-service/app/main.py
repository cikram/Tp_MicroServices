"""Service Livraison de LivrEat (Python / FastAPI), port 8083."""
import asyncio
import logging
from contextlib import asynccontextmanager

from fastapi import FastAPI, HTTPException, Request
from fastapi.exceptions import RequestValidationError
from fastapi.responses import JSONResponse
from prometheus_fastapi_instrumentator import Instrumentator

from app import admin
from app.consumer import run_consumer
from app.estimation import estimate
from app.schemas import DeliveryResponse, EstimationRequest, EstimationResponse
from app.store import DeliveryStore
from app.telemetry import setup_telemetry

logging.basicConfig(level=logging.INFO, format="%(asctime)s %(levelname)s %(name)s : %(message)s")

log = logging.getLogger("livraison.api")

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

# TP5 : interface d'administration (latence artificielle)
app.include_router(admin.router)

# TP5 : métriques Prometheus sur GET /metrics (les routes d'administration ne sont pas mesurées)
Instrumentator(excluded_handlers=["/metrics", "/health", "/admin/.*"]).instrument(app).expose(
    app, include_in_schema=False)

# TP5 : traces OpenTelemetry (envoyées à Jaeger) et identifiant de trace dans les logs
setup_telemetry(app)


@app.exception_handler(RequestValidationError)
async def validation_error_handler(request: Request, exc: RequestValidationError) -> JSONResponse:
    """Erreurs de validation au format Problem Details (RFC 9457), comme celles de Commande."""
    errors = {str(error["loc"][-1]): error["msg"] for error in exc.errors()}
    return JSONResponse(
        status_code=422,
        media_type="application/problem+json",
        content={
            "type": "about:blank",
            "title": "Unprocessable Content",
            "status": 422,
            "detail": "La requête contient des données invalides",
            "instance": request.url.path,
            "errors": errors,
        },
    )


@app.get("/health")
def health() -> dict:
    return {"status": "UP"}


# Partie 3 : estimation de livraison
@app.post("/api/v1/estimations", response_model=EstimationResponse)
def create_estimation(request: EstimationRequest) -> EstimationResponse:
    admin.simulate_latency()
    minutes, fee = estimate(request.delivery_address, request.item_count)
    log.info("Estimation : adresse '%s', %s article(s), %s min", request.delivery_address, request.item_count, minutes)
    return EstimationResponse(estimated_minutes=minutes, delivery_fee=fee)


# Partie 4 : livraison planifiée pour une commande
@app.get("/api/v1/livraisons/{order_id}", response_model=DeliveryResponse)
def get_delivery(order_id: int) -> DeliveryResponse:
    delivery = store.get(order_id)
    if delivery is None:
        raise HTTPException(status_code=404, detail=f"Aucune livraison planifiée pour la commande {order_id}")
    return delivery
