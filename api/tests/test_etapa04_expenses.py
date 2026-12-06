from fastapi.testclient import TestClient


def register_and_login(client: TestClient, email: str, role: str) -> dict[str, str]:
    credentials = {"email": email, "password": "Password123!"}
    response = client.post("/auth/register", json={**credentials, "name": "Cuenta de prueba", "role": role})
    assert response.status_code == 201
    response = client.post("/auth/login", json=credentials)
    assert response.status_code == 200
    return {"Authorization": f"Bearer {response.json()['access_token']}"}


def test_client_manages_only_own_expenses(client: TestClient):
    owner = register_and_login(client, "cliente@example.com", "cliente")
    other = register_and_login(client, "otro@example.com", "cliente")
    accountant = register_and_login(client, "contador@example.com", "contador")
    expense = {"amount": "12.30", "expense_date": "2026-01-31", "category": "comida"}

    assert client.post("/expenses", json=expense).status_code == 401
    assert client.post("/expenses", json=expense, headers=accountant).status_code == 403
    for amount in ("0.00", "1.234", "10000000000.00", 123):
        assert client.post("/expenses", json={**expense, "amount": amount}, headers=owner).status_code == 422

    response = client.post("/expenses", json=expense, headers=owner)
    assert response.status_code == 201
    created = response.json()
    assert created["amount"] == "12.30"
    path = f"/expenses/{created['id']}"
    assert client.get(path, headers=owner).json() == created
    assert client.get(path, headers=other).status_code == 404
    assert client.put(path, json=expense, headers=other).status_code == 404
    assert client.delete(path, headers=other).status_code == 404
    assert client.get("/expenses?month=2026-01", headers=other).json() == []
    assert client.get("/expenses?month=2026-02", headers=owner).json() == []
    assert client.get("/expenses?month=2026-01", headers=owner).json() == [created]
    assert client.get("/expenses?month=0000-01", headers=owner).status_code == 422

    response = client.put(path, json={**expense, "amount": "15.00"}, headers=owner)
    assert response.status_code == 200
    assert response.json()["amount"] == "15.00"
    assert client.delete(path, headers=owner).status_code == 204
    assert client.get(path, headers=owner).status_code == 404
