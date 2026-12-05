import os

# Never hard-code real secrets. In Codespaces, set LIFFEY_SECRET as a Codespaces secret.
SECRET = os.environ.get("LIFFEY_SECRET", "dev-secret-change-me")
EXPORT_BUCKET = os.environ.get("EXPORT_BUCKET", "liffey-exports")
