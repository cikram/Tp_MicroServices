"""Test de contrat côté fournisseur : Livraison rejoue le contrat attendu par Commande.

Le fichier contrats/estimation-v1.json est partagé avec Commande : si ce test échoue après une modification
de Livraison, c'est que le changement casse l'échange (il faut en parler à l'équipe de Commande).
"""
import json
from pathlib import Path

import pytest
from fastapi.testclient import TestClient

from app import main

CONTRAT = json.loads((Path(__file__).parents[2] / "contrats" / "estimation-v1.json").read_text(encoding="utf-8"))


@pytest.fixture
def client():
    main.KAFKA_ENABLED = False
    with TestClient(main.app) as c:
        yield c


def test_livraison_respecte_le_contrat_estimation(client):
    # À COMPLÉTER : envoyer au chemin CONTRAT["requete"]["chemin"] le corps CONTRAT["requete"]["corps"],
    # puis vérifier le code de réponse et le corps attendus dans CONTRAT["reponse"]
    pass
