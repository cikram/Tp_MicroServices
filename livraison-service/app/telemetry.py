"""Observabilité du service Livraison : traces OpenTelemetry et logs corrélés.

Ce fichier est fourni. Il fait trois choses :
- crée un fournisseur de traces qui envoie les spans à Jaeger (protocole OTLP, port 4318) ;
- crée un span pour chaque requête reçue par FastAPI, en reprenant l'en-tête « traceparent » de l'appelant ;
- ajoute l'identifiant de trace à chaque ligne de log, avec une présentation proche de celle de Spring Boot.
"""
import logging
import os

from opentelemetry import propagate, trace
from opentelemetry.exporter.otlp.proto.http.trace_exporter import OTLPSpanExporter
from opentelemetry.instrumentation.fastapi import FastAPIInstrumentor
from opentelemetry.sdk.resources import Resource
from opentelemetry.sdk.trace import TracerProvider
from opentelemetry.sdk.trace.export import BatchSpanProcessor

SERVICE_NAME = "livraison-service"
# Adresse du point de réception OTLP/HTTP de Jaeger ; remplaçable par une variable d'environnement
OTLP_TRACES_ENDPOINT = os.getenv("OTLP_TRACES_ENDPOINT", "http://localhost:4318/v1/traces")
# Présentation proche de Spring Boot : [nom du service, identifiant de trace, identifiant de span]
LOG_FORMAT = ("%(asctime)s %(levelname)s [" + SERVICE_NAME
              + ",%(otelTraceID)s,%(otelSpanID)s] %(name)s : %(message)s")


def _add_trace_ids_to_log_records() -> None:
    """Ajoute à chaque enregistrement de log l'identifiant de la trace et du span en cours (« - » s'il n'y en a pas)."""
    previous_factory = logging.getLogRecordFactory()

    def factory(*args, **kwargs):
        record = previous_factory(*args, **kwargs)
        context = trace.get_current_span().get_span_context()
        record.otelTraceID = format(context.trace_id, "032x") if context.is_valid else "-"
        record.otelSpanID = format(context.span_id, "016x") if context.is_valid else "-"
        return record

    logging.setLogRecordFactory(factory)


def setup_telemetry(app, exporter=None) -> None:
    """Branche les traces et la corrélation des logs sur l'application FastAPI.

    La variable d'environnement OTEL_SDK_DISABLED=true désactive tout (utile pour les tests).
    """
    if os.getenv("OTEL_SDK_DISABLED", "false").lower() == "true":
        return

    provider = TracerProvider(resource=Resource.create({"service.name": SERVICE_NAME}))
    provider.add_span_processor(BatchSpanProcessor(exporter or OTLPSpanExporter(endpoint=OTLP_TRACES_ENDPOINT)))
    trace.set_tracer_provider(provider)

    # /health et /metrics sont appelés en continu : on ne les trace pas
    FastAPIInstrumentor.instrument_app(app, tracer_provider=provider, excluded_urls="health,metrics")

    # Ajoute otelTraceID et otelSpanID à chaque enregistrement de log, puis les affiche
    _add_trace_ids_to_log_records()
    root = logging.getLogger()
    if not root.handlers:
        logging.basicConfig(level=logging.INFO)
    for handler in root.handlers:
        handler.setFormatter(logging.Formatter(LOG_FORMAT))


def context_from_headers(headers):
    """Reconstruit le contexte de trace à partir des en-têtes d'un message Kafka.

    Avec aiokafka, `message.headers` est une liste de couples (nom, valeur en octets).
    """
    carrier = {name: value.decode() for name, value in (headers or [])}
    return propagate.extract(carrier)
