def test_health_is_up(client):
    r = client.get("/health")
    assert r.status_code == 200
    assert r.json() == {"status": "UP"}


def test_appointments_need_a_token(client):
    assert client.get("/v1/appointments/1").status_code == 401
