"""Génère du trafic sur Commande : envoie des commandes à intervalle régulier et affiche le résultat.

Usage : python trafic.py              (20 commandes, une toutes les 0,5 s)
        python trafic.py --n 60 --pause 0.2
Arrêt anticipé : Ctrl+C. Aucune bibliothèque à installer.
"""
import argparse
import json
import time
import urllib.error
import urllib.request
from collections import Counter

URL = "http://localhost:8082/api/v1/orders"
COMMANDE = {
    "restaurantId": 1,
    "customerName": "Client de test",
    "deliveryAddress": "12 avenue Mohammed V, Rabat",
    "lines": [{"dishId": 1, "quantity": 2}, {"dishId": 2, "quantity": 1}],
}


def envoyer() -> tuple[int, float, bool]:
    """Envoie une commande ; renvoie (code HTTP, durée en secondes, estimation reçue ?)."""
    requete = urllib.request.Request(URL, data=json.dumps(COMMANDE).encode(),
                                     headers={"Content-Type": "application/json"}, method="POST")
    debut = time.perf_counter()
    try:
        with urllib.request.urlopen(requete, timeout=10) as reponse:
            corps = json.loads(reponse.read())
            return reponse.status, time.perf_counter() - debut, corps.get("estimatedMinutes") is not None
    except urllib.error.HTTPError as erreur:
        return erreur.code, time.perf_counter() - debut, False
    except OSError:
        return 0, time.perf_counter() - debut, False


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--n", type=int, default=20, help="nombre de commandes")
    parser.add_argument("--pause", type=float, default=0.5, help="pause entre deux commandes, en secondes")
    args = parser.parse_args()

    codes = Counter()
    sans_estimation = 0
    durees = []
    try:
        for i in range(1, args.n + 1):
            code, duree, estimation = envoyer()
            codes[code] += 1
            durees.append(duree)
            if code == 201 and not estimation:
                sans_estimation += 1
            print(f"{i:3d}  HTTP {code or 'aucune réponse'}  {duree * 1000:6.0f} ms  "
                  f"{'estimation reçue' if estimation else 'sans estimation'}")
            time.sleep(args.pause)
    except KeyboardInterrupt:
        print("Interrompu.")
    if durees:
        print(f"\nRésumé : {dict(codes)}, {sans_estimation} sans estimation, "
              f"durée moyenne {sum(durees) / len(durees) * 1000:.0f} ms")


if __name__ == "__main__":
    main()
