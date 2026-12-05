import base64  # noqa: F401  (you will need these for LL-52)
import hashlib  # noqa: F401
import hmac  # noqa: F401
import json  # noqa: F401


def sign(payload: dict, secret: str) -> str:
    """LL-52: base64url(json.dumps(payload, sort_keys=True)) + "." + hex HMAC-SHA256 of that part."""
    raise NotImplementedError("LL-52")


def verify(token: str, secret: str):
    """LL-52: return the payload dict if the signature is valid, else None (also None if malformed)."""
    raise NotImplementedError("LL-52")
