"""LL-62 acceptance: CI runs finished acceptance tests and builds the Docker image on every PR."""
from pathlib import Path

CI = Path(__file__).resolve().parents[4] / ".github" / "workflows" / "ci.yml"


def text():
    return CI.read_text()


def test_runs_on_pull_requests():
    assert "pull_request" in text()


def test_runs_acceptance_tests():
    t = text()
    assert "tests/acceptance" in t, "add a step that runs the acceptance tests of finished tickets"


def test_builds_docker_image():
    t = text()
    assert "docker build" in t or "docker/build-push-action" in t


def test_tags_image_with_commit_sha():
    t = text()
    assert "github.sha" in t, "tag the image with ${{ github.sha }}, not latest"
