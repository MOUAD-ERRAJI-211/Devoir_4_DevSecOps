"""Devoir 3 : utilisation du client Python genere par Swagger Codegen a partir de docs/openapi.json.

    pip install -r codegen/python-client/requirements.txt
    python codegen/demo_python_client.py                         # API sur http://localhost:8080
    python codegen/demo_python_client.py http://localhost:8090   # API deployee par le pipeline

Aucune ligne d'appel HTTP n'est ecrite a la main : les classes ModelsApi, UsersApi et les modeles
(ModelCreate, ...) viennent du code genere dans codegen/python-client/ml_registry_client.
"""
import os
import sys

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "python-client"))

import ml_registry_client  # noqa: E402
from ml_registry_client.rest import ApiException  # noqa: E402

config = ml_registry_client.Configuration()
config.host = sys.argv[1] if len(sys.argv) > 1 else "http://localhost:8080"
client = ml_registry_client.ApiClient(config)
models = ml_registry_client.ModelsApi(client)
users = ml_registry_client.UsersApi(client)

print(f"Client Python genere -> {config.host}\n")

print("1) list_models(framework='pytorch', sort='-downloads', limit=5)")
page = models.list_models(framework="pytorch", sort="-downloads", limit=5)
print(f"   total = {page.total}")
for m in page.data:
    print(f"   - {m.name:<18} {m.downloads:>6} telechargements  ({m.owner.first_name} {m.owner.last_name})")

print("\n2) get_model(id) : objet ModelFull type")
full = models.get_model(page.data[0].id)
print(f"   {type(full).__name__} : {full.name} v{full.version}, tags = {full.tags}")

print("\n3) create_model(ModelCreate(...)) puis delete_model(id)")
owner = users.list_users(limit=5).data[0]
body = ml_registry_client.ModelCreate(name="codegen-python-demo", description="Cree par le client Python genere",
                                      framework="sklearn", version="1.0.0", tags=["codegen"], owner=owner.id)
created = models.create_model(body)
print(f"   cree : {created.name} (id {created.id})")
models.delete_model(created.id)
print("   supprime")

print("\n4) erreur de validation renvoyee par l'API -> ApiException")
try:
    models.create_model(ml_registry_client.ModelCreate(name="x", framework="keras", version="1", owner=owner.id),
                        accept_language="fr")
except ApiException as e:
    print(f"   HTTP {e.status} : {e.body.decode('utf-8') if isinstance(e.body, bytes) else e.body}")
