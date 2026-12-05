"""In-memory data for local development. Production uses Postgres; the shapes are the same."""

APPOINTMENTS = [
    {"id": 1, "clinic_id": 3, "patient_id": "P1", "patient_name": "Aoife Byrne", "phone": "+353871234567", "appt_at": "2026-12-09T14:00:00", "status": "BOOKED"},
    {"id": 2, "clinic_id": 3, "patient_id": "P2", "patient_name": "Brian Walsh", "phone": "+353861112223", "appt_at": "2026-12-09T15:30:00", "status": "BOOKED"},
    {"id": 3, "clinic_id": 4, "patient_id": "P3", "patient_name": "Ciara Doyle", "phone": "+353851239876", "appt_at": "2026-12-10T09:15:00", "status": "BOOKED"},
    {"id": 4, "clinic_id": 7, "patient_id": "P4", "patient_name": "Dara Kelly", "phone": "+353831234111", "appt_at": "2026-12-10T11:00:00", "status": "CANCELLED"},
]

# Message delivery state, filled by SMS provider webhooks (LL-60).
MESSAGE_STATUS = {}   # msg_id -> (ts, status)
SEEN_EVENTS = set()   # event ids already processed


def get_appointment(appt_id):
    return next((a for a in APPOINTMENTS if a["id"] == appt_id), None)


def appointments_for_clinic(clinic_id):
    return [a for a in APPOINTMENTS if a["clinic_id"] == clinic_id]
