import pytest
from fastapi.testclient import TestClient

from app import store
from app.main import app


@pytest.fixture
def client():
    store.MESSAGE_STATUS.clear()
    store.SEEN_EVENTS.clear()
    return TestClient(app)
