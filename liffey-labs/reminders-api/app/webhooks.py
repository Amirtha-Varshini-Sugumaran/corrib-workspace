def apply_events(status: dict, seen: set, events: list) -> int:
    """LL-60: apply SMS provider events.

    Each event: {"event_id", "msg_id", "status", "ts"}.
    - ignore event ids already in `seen` (and add new ones)
    - keep, per msg_id, the status with the LATEST ts: status[msg_id] = (ts, status)
    Return how many events were applied (not counting duplicates).
    """
    raise NotImplementedError("LL-60")
