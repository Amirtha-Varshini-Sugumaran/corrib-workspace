"""LL-41 acceptance: reminder send time respects quiet hours."""
from datetime import datetime as D

from app.scheduling import send_time

NOW = D(2026, 12, 1, 9, 0)


def test_daytime():
    assert send_time(D(2026, 12, 9, 14, 0), NOW) == D(2026, 12, 8, 14, 0)


def test_late_evening_moves_to_20():
    assert send_time(D(2026, 12, 9, 22, 30), NOW) == D(2026, 12, 8, 20, 0)


def test_early_morning_moves_to_evening_before():
    assert send_time(D(2026, 12, 9, 7, 15), NOW) == D(2026, 12, 7, 20, 0)


def test_boundaries():
    assert send_time(D(2026, 12, 9, 21, 0), NOW) == D(2026, 12, 8, 20, 0)
    assert send_time(D(2026, 12, 9, 8, 0), NOW) == D(2026, 12, 8, 8, 0)


def test_booked_late_sends_now():
    assert send_time(D(2026, 12, 1, 15, 0), D(2026, 12, 1, 10, 5)) == D(2026, 12, 1, 10, 5)


def test_custom_lead():
    assert send_time(D(2026, 12, 9, 14, 0), NOW, lead_hours=2) == D(2026, 12, 9, 12, 0)
