def test_neon_connection_string_uses_psycopg_and_preserves_tls(api_settings, monkeypatch, tmp_path):
    monkeypatch.delenv("DATABASE_URL", raising=False)
    env_file = tmp_path / ".env.local"
    env_file.write_text(
        'DATABASE_URL="postgresql://demo:sample@db.example.com/ticketscan?sslmode=require&channel_binding=require"\n'
    )

    settings = api_settings(_env_file=env_file)

    assert settings.database_url == (
        "postgresql+psycopg://demo:sample@db.example.com/ticketscan?sslmode=require&channel_binding=require"
    )


def test_explicit_database_url_overrides_dotenv(api_settings, monkeypatch, tmp_path):
    env_file = tmp_path / ".env.local"
    env_file.write_text("DATABASE_URL=postgresql://demo:sample@db.example.com/ticketscan\n")
    monkeypatch.setenv("DATABASE_URL", "sqlite://")

    assert api_settings(_env_file=env_file).database_url == "sqlite://"
