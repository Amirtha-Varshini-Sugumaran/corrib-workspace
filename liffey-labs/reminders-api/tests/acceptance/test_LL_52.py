"""LL-52 acceptance: signed tokens, and the API rejects forged ones."""
import base64
import json

from app.tokens import sign, verify


def test_round_trip():
    t = sign({"user": 7, "clinic_id": 3}, "k")
    assert verify(t, "k") == {"user": 7, "clinic_id": 3}
    assert t.count(".") == 1 and len(t.split(".")[1]) == 64


def test_wrong_secret_and_malformed():
    assert verify(sign({"a": 1}, "k"), "other") is None
    for bad in ["", "abc", "a.b", "a.b.c"]:
        assert verify(bad, "k") is None


def test_tampered_payload_rejected():
    t = sign({"user": 7, "role": "receptionist"}, "k")
    _, sig = t.split(".")
    fake = base64.urlsafe_b64encode(json.dumps({"role": "clinic_admin", "user": 7}, sort_keys=True).encode()).decode()
    assert verify(fake + "." + sig, "k") is None


def test_api_accepts_valid_and_rejects_forged(client):
    tok = client.post("/v1/dev/token", json={"user": 1, "role": "clinic_admin", "clinic_id": 3}).json()["token"]
    assert client.get("/v1/appointments/1", headers={"Authorization": "Bearer " + tok}).status_code == 200
    assert client.get("/v1/appointments/1", headers={"Authorization": "Bearer " + tok[:-2] + "00"}).status_code == 401
