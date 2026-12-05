"""LL-60 acceptance: webhooks are idempotent and order-safe."""

def post(client, events):
    return client.post("/v1/webhooks/sms", json=events)


def test_out_of_order_and_duplicates(client):
    r = post(client, [
        {"event_id": "e2", "msg_id": "m1", "status": "delivered", "ts": 5},
        {"event_id": "e1", "msg_id": "m1", "status": "sent", "ts": 3},
        {"event_id": "e2", "msg_id": "m1", "status": "delivered", "ts": 5},
    ])
    assert r.json() == {"applied": 2}
    assert client.get("/v1/messages/m1").json()["status"] == "delivered"


def test_redelivery_across_calls(client):
    ev = [{"event_id": "x1", "msg_id": "m9", "status": "failed", "ts": 9}]
    assert post(client, ev).json() == {"applied": 1}
    assert post(client, ev).json() == {"applied": 0}
    assert client.get("/v1/messages/m9").json()["status"] == "failed"


def test_unknown_message_404(client):
    assert client.get("/v1/messages/nope").status_code == 404
