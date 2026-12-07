from fastapi.testclient import TestClient


def account(client: TestClient, name: str, role: str):
    credentials = {"email": f"{name}@example.com", "password": "PruebaLocal123"}
    registration = client.post("/auth/register", json={**credentials, "role": role, "name": name})
    assert registration.status_code == 201
    login = client.post("/auth/login", json=credentials)
    assert login.status_code == 200
    return registration.json()["id"], {"Authorization": "Bearer " + login.json()["access_token"]}


def test_contact_and_device_ownership(client):
    _, first = account(client, "cliente1", "cliente")
    _, second = account(client, "contador1", "contador")
    message = {"name": "Usuario", "email": "pruebas@example.com", "message": "Mensaje de prueba"}
    assert client.post("/contact", json=message).status_code == 401
    assert client.post("/contact", json=message, headers=first).status_code == 201
    assert client.post("/contact", json={**message, "message": "  "}, headers=second).status_code == 422
    device = {"fcm_token": "token-sintetico-de-prueba", "platform": "android"}
    registered = client.post("/devices", json=device, headers=first)
    assert registered.status_code == 201
    identifier = registered.json()["id"]
    assert client.post("/devices", json=device, headers=second).json()["id"] == identifier
    assert client.delete(f"/devices/{identifier}", headers=first).status_code == 404
    assert client.delete(f"/devices/{identifier}", headers=second).status_code == 204


def test_monthly_review_requires_an_accepted_link(client, monkeypatch):
    notifications = []
    monkeypatch.setattr("app.modules.links.router.notify",
                        lambda recipient, title, body, data: notifications.append((recipient, data["type"])))
    client_id, customer = account(client, "consumidor", "cliente")
    accountant_id, accountant = account(client, "contabilidad", "contador")
    _, unrelated = account(client, "otro", "contador")
    invitation = {"client_email": "consumidor@example.com"}
    summary_path = f"/clients/{client_id}/summary?month=2026-12"
    review_path = f"/clients/{client_id}/reviews"
    assert client.get(summary_path, headers=accountant).status_code == 403
    assert client.post("/links/invitations", headers=customer, json=invitation).status_code == 403
    invited = client.post("/links/invitations", headers=accountant, json=invitation)
    assert invited.status_code == 201
    link_id = invited.json()["id"]
    assert client.post("/links/invitations", headers=accountant, json=invitation).status_code == 409
    assert client.get("/links/invitations/pending", headers=customer).json()[0]["id"] == link_id
    assert client.get(summary_path, headers=accountant).status_code == 403
    assert client.post(f"/links/invitations/{link_id}/accept", headers=customer).status_code == 200
    assert client.post(f"/links/invitations/{link_id}/accept", headers=customer).status_code == 404
    assert notifications == [(client_id, "invitation_received"), (accountant_id, "invitation_accepted")]
    assert client.get("/links/clients", headers=accountant).json()[0]["id"] == client_id
    expense = {"amount": "123.45", "expense_date": "2026-12-06", "category": "comida"}
    assert client.post("/expenses", headers=customer, json=expense).status_code == 201
    result = client.get(summary_path, headers=accountant)
    assert result.status_code == 200
    assert result.json()["total"] == "123.45"
    assert client.get(summary_path, headers=unrelated).status_code == 403
    assert client.post(review_path, headers=accountant, json={"month": "2026-12"}).status_code == 201
    assert client.post(review_path, headers=accountant, json={"month": "2026-12"}).status_code == 409
    assert client.get("/expenses/summary?month=2026-12", headers=customer).json()["reviewed"] is True
    assert client.delete(f"/links/{link_id}", headers=customer).status_code == 204
    assert client.get(summary_path, headers=accountant).status_code == 403
