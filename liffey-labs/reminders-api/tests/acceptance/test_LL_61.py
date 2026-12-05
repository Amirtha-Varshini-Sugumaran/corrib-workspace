"""LL-61 acceptance: a production-ready Dockerfile. (./corrib verify LL-61 also builds and runs it.)"""
from pathlib import Path

DOCKERFILE = Path(__file__).resolve().parents[2] / "Dockerfile"


def lines():
    return [l.strip() for l in DOCKERFILE.read_text().splitlines() if l.strip() and not l.strip().startswith("#")]


def test_pinned_slim_base():
    base = lines()[0]
    assert base.startswith("FROM python:3.12-slim"), base


def test_dependencies_before_code():
    ls = lines()
    req = next(i for i, l in enumerate(ls) if l.startswith("COPY requirements.txt"))
    pip = next(i for i, l in enumerate(ls) if l.startswith("RUN") and "pip install" in l)
    code = next(i for i, l in enumerate(ls) if l.startswith("COPY . ") or l.startswith("COPY app"))
    assert req < pip < code


def test_no_secrets_in_image():
    for l in lines():
        if l.startswith("ENV"):
            assert "SECRET" not in l.upper() and "TOKEN" not in l.upper(), l


def test_runs_as_non_root():
    assert any(l.startswith("USER ") and "root" not in l for l in lines())


def test_starts_uvicorn_on_8000():
    cmd = [l for l in lines() if l.startswith("CMD")][-1]
    assert "uvicorn" in cmd and "8000" in cmd and "0.0.0.0" in cmd
