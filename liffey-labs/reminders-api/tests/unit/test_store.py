from app import store


def test_get_appointment_found_and_missing():
    assert store.get_appointment(1)["clinic_id"] == 3
    assert store.get_appointment(999) is None


def test_appointments_for_clinic():
    assert [a["id"] for a in store.appointments_for_clinic(3)] == [1, 2]
