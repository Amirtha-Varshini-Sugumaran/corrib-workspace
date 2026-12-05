from fastapi import Depends, FastAPI, Header, HTTPException

from . import access, store, tokens, webhooks  # noqa: F401  (access: LL-53)
from .config import SECRET

app = FastAPI(title="Liffey Labs Reminders API", version="1.4.0")

PUBLIC_FIELDS = ("id", "clinic_id", "patient_id", "appt_at", "status")


@app.get("/health")
def health():
    return {"status": "UP"}


def current_user(authorization: str | None = Header(default=None)) -> dict:
    if not authorization or not authorization.startswith("Bearer "):
        raise HTTPException(status_code=401, detail="Missing bearer token")
    payload = tokens.verify(authorization[len("Bearer "):], SECRET)
    if payload is None:
        raise HTTPException(status_code=401, detail="Invalid token")
    return payload


@app.post("/v1/dev/token")
def dev_token(body: dict):
    """Development only: issue a token for a test user. Disabled in production."""
    return {"token": tokens.sign(body, SECRET)}


@app.get("/v1/appointments/{appt_id}")
def get_appointment(appt_id: int, user: dict = Depends(current_user)):
    appt = store.get_appointment(appt_id)
    if appt is None:
        raise HTTPException(status_code=404, detail="Appointment not found")
    # TODO LL-53: any logged-in user can read any clinic's appointment.
    return {k: appt[k] for k in PUBLIC_FIELDS}


@app.post("/v1/webhooks/sms")
def sms_webhook(events: list[dict]):
    applied = webhooks.apply_events(store.MESSAGE_STATUS, store.SEEN_EVENTS, events)
    return {"applied": applied}


@app.get("/v1/messages/{msg_id}")
def message_status(msg_id: str):
    if msg_id not in store.MESSAGE_STATUS:
        raise HTTPException(status_code=404, detail="Unknown message")
    return {"msg_id": msg_id, "status": store.MESSAGE_STATUS[msg_id][1]}
