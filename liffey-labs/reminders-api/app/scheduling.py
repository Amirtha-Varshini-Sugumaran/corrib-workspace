from datetime import datetime, timedelta  # noqa: F401  (timedelta: LL-41)


def send_time(appt_at: datetime, now: datetime, lead_hours: int = 24) -> datetime:
    """LL-41: when should the reminder go out?

    lead_hours before the appointment, never in quiet hours (21:00-08:00):
    - lands at 21:00 or later -> 20:00 the same evening
    - lands before 08:00 -> 20:00 the evening before
    - result already in the past -> now
    """
    raise NotImplementedError("LL-41")
