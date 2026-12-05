"""LL-53 acceptance: tenant isolation. Other clinics' data looks like 'not found'."""
from app.access import can_view


def auth(client, **user):
    tok = client.post("/v1/dev/token", json=user).json()["token"]
    return {"Authorization": "Bearer " + tok}


def test_rules():
    u = lambda **k: {"role": None, "clinic_id": None, "patient_id": None, "granted": [], **k}
    assert can_view(u(role="receptionist", clinic_id=3), {"clinic_id": 3, "patient_id": "P1"})
    assert not can_view(u(role="receptionist", clinic_id=3), {"clinic_id": 4, "patient_id": "P1"})
    assert can_view(u(role="patient", patient_id="P1"), {"clinic_id": 3, "patient_id": "P1"})
    assert not can_view(u(role="patient", patient_id=None), {"clinic_id": 3, "patient_id": None})
    assert can_view(u(role="support", granted=[7]), {"clinic_id": 7, "patient_id": "P4"})
    assert not can_view(u(role="support", granted=[3]), {"clinic_id": 7, "patient_id": "P4"})
    assert not can_view(u(role="intern", clinic_id=3), {"clinic_id": 3, "patient_id": "P1"})


def test_own_clinic_ok(client):
    h = auth(client, user=1, role="receptionist", clinic_id=3, granted=[])
    assert client.get("/v1/appointments/2", headers=h).status_code == 200


def test_other_clinic_is_404_not_403(client):
    h = auth(client, user=1, role="receptionist", clinic_id=3, granted=[])
    r = client.get("/v1/appointments/3", headers=h)
    assert r.status_code == 404, "other clinics' records must look like they don't exist"


def test_no_personal_fields_returned(client):
    h = auth(client, user=1, role="clinic_admin", clinic_id=3, granted=[])
    body = client.get("/v1/appointments/1", headers=h).json()
    assert "phone" not in body and "patient_name" not in body
