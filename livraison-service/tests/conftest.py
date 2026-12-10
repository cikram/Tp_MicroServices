"""Configuration des tests : pas d'envoi de traces vers Jaeger pendant les tests."""
import os

os.environ["OTEL_SDK_DISABLED"] = "true"
