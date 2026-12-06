import pytest
from fastapi.testclient import TestClient
from pydantic import ValidationError
from sqlalchemy import create_engine
from sqlalchemy.orm import sessionmaker
from sqlalchemy.pool import StaticPool

@pytest.fixture()
def api_settings(monkeypatch):
    monkeypatch.setenv("JWT_SECRET", "clave-de-prueba-exclusiva-para-la-suite-local")
    from app.core.config import Settings

    return Settings


@pytest.mark.parametrize("secret", [None, "cambia-este-secreto-por-uno-largo-y-aleatorio"])
def test_jwt_secret_is_required(api_settings, monkeypatch, secret):
    if secret is None:
        monkeypatch.delenv("JWT_SECRET")
    else:
        monkeypatch.setenv("JWT_SECRET", secret)

    with pytest.raises(ValidationError, match="jwt_secret"):
        api_settings(_env_file=None)


@pytest.fixture()
def client(monkeypatch, api_settings):
    from app.core.database import get_db
    from app.main import app

    engine = create_engine(
        "sqlite://",
        connect_args={"check_same_thread": False},
        poolclass=StaticPool,
    )
    monkeypatch.setattr("app.main.engine", engine)
    TestingSessionLocal = sessionmaker(autocommit=False, autoflush=False, bind=engine)

    def override_get_db():
        db = TestingSessionLocal()
        try:
            yield db
        finally:
            db.close()

    app.dependency_overrides[get_db] = override_get_db
    try:
        with TestClient(app) as test_client:
            yield test_client
    finally:
        app.dependency_overrides.pop(get_db, None)
        engine.dispose()


def test_health_endpoint(client: TestClient):
    res = client.get("/health")
    assert res.status_code == 200
    assert res.json() == {"status": "ok"}


def test_register_login_and_me_for_both_roles(client: TestClient):
    for idx, role in enumerate(("cliente", "contador"), start=1):
        email = f"usuario{idx}@example.com"
        password = "Password123!"

        reg = client.post(
            "/auth/register",
            json={
                "name": f"Usuario {role}",
                "email": email.upper(),
                "password": password,
                "role": role,
            },
        )
        assert reg.status_code == 201
        reg_body = reg.json()
        assert reg_body["email"] == email
        assert reg_body["role"] == role
        assert "password_hash" not in reg_body

        login = client.post(
            "/auth/login",
            json={"email": email, "password": password},
        )
        assert login.status_code == 200
        login_body = login.json()
        assert login_body["token_type"] == "bearer"
        assert login_body["user"]["email"] == email
        assert login_body["user"]["role"] == role

        me = client.get(
            "/users/me",
            headers={"Authorization": f"Bearer {login_body['access_token']}"},
        )
        assert me.status_code == 200
        assert me.json()["email"] == email
        assert me.json()["role"] == role


def test_register_duplicate_email_returns_409(client: TestClient):
    payload = {
        "name": "Ana Cliente",
        "email": "ana@example.com",
        "password": "Password123!",
        "role": "cliente",
    }
    first = client.post("/auth/register", json=payload)
    assert first.status_code == 201

    second = client.post(
        "/auth/register",
        json={**payload, "email": "ANA@example.com"},
    )
    assert second.status_code == 409


def test_register_invalid_role_returns_422(client: TestClient):
    res = client.post(
        "/auth/register",
        json={
            "name": "Admin",
            "email": "admin@example.com",
            "password": "Password123!",
            "role": "admin",
        },
    )
    assert res.status_code == 422


def test_register_requires_eight_characters(client: TestClient):
    payload = {
        "name": "Cuenta de prueba",
        "email": "registro@example.com",
        "role": "cliente",
    }
    short_password = client.post("/auth/register", json={**payload, "password": "1234567"})
    assert short_password.status_code == 422

    minimum_password = client.post("/auth/register", json={**payload, "password": "12345678"})
    assert minimum_password.status_code == 201


@pytest.mark.parametrize("password", ["", "        ", "\t\n\u00a0\u0085" * 2])
def test_auth_rejects_passwords_without_content(client: TestClient, password: str):
    credentials = {"email": "espacios@example.com", "password": password}
    register = client.post(
        "/auth/register",
        json={**credentials, "name": "Cuenta de prueba", "role": "cliente"},
    )
    login = client.post("/auth/login", json=credentials)

    assert register.status_code == 422
    assert login.status_code == 422


def test_auth_preserves_spaces_in_passwords_with_content(client: TestClient):
    credentials = {"email": "clave@example.com", "password": "  clave "}
    register = client.post(
        "/auth/register",
        json={**credentials, "name": "Cuenta de prueba", "role": "cliente"},
    )
    login = client.post("/auth/login", json=credentials)
    trimmed_login = client.post(
        "/auth/login",
        json={**credentials, "password": credentials["password"].strip()},
    )

    assert register.status_code == 201
    assert login.status_code == 200
    assert trimmed_login.status_code == 401


def test_login_wrong_password_returns_401(client: TestClient):
    client.post(
        "/auth/register",
        json={
            "name": "Carlos",
            "email": "carlos@example.com",
            "password": "Password123!",
            "role": "cliente",
        },
    )
    res = client.post(
        "/auth/login",
        json={"email": "carlos@example.com", "password": "WrongPassword"},
    )
    assert res.status_code == 401


def test_users_me_without_or_invalid_token_returns_401(client: TestClient):
    no_token = client.get("/users/me")
    assert no_token.status_code == 401

    bad_token = client.get("/users/me", headers={"Authorization": "Bearer token-invalido"})
    assert bad_token.status_code == 401
