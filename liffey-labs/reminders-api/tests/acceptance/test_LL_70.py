"""LL-70 acceptance: GDPR-safe CSV export to S3 (tested with moto; ./corrib live LL-70 runs it against LocalStack)."""
import csv
import io

import boto3
from moto import mock_aws

from app import store
from app.export import export_appointments


@mock_aws
def test_export():
    s3 = boto3.client("s3", region_name="eu-west-1")
    s3.create_bucket(Bucket="liffey-exports", CreateBucketConfiguration={"LocationConstraint": "eu-west-1"})
    key = export_appointments(s3, "liffey-exports", 3, store.APPOINTMENTS, "2026-12-05")
    assert key == "exports/clinic-3/2026-12-05.csv"
    obj = s3.get_object(Bucket="liffey-exports", Key=key)
    assert obj["ContentType"] == "text/csv"
    assert obj.get("ServerSideEncryption") == "AES256"
    rows = list(csv.reader(io.StringIO(obj["Body"].read().decode())))
    assert rows[0] == ["appointment_id", "patient_id", "appt_at", "status"]
    assert [r[0] for r in rows[1:]] == ["1", "2"]
    text = "".join(",".join(r) for r in rows)
    assert "Aoife" not in text and "+353" not in text
