import csv  # noqa: F401  (you will need this for LL-70)
import io  # noqa: F401


def export_appointments(s3, bucket: str, clinic_id: int, appointments: list, today: str) -> str:
    """LL-70: export a clinic's appointments to S3 as CSV for their records.

    - key: exports/clinic-<clinic_id>/<today>.csv
    - columns, in this order: appointment_id, patient_id, appt_at, status
    - NO patient names or phone numbers (GDPR data minimisation)
    - only that clinic's appointments, sorted by appt_at
    - ContentType text/csv, ServerSideEncryption AES256
    Return the key.
    """
    raise NotImplementedError("LL-70")
