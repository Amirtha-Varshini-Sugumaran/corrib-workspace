"""Run the LL-70 export against LocalStack (a local copy of AWS started by ./corrib up)."""
import datetime
import os
import sys

import boto3

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
from app import store  # noqa: E402
from app.config import EXPORT_BUCKET  # noqa: E402
from app.export import export_appointments  # noqa: E402

s3 = boto3.client("s3", endpoint_url=os.environ.get("AWS_ENDPOINT_URL", "http://localhost:4566"),
                  region_name="eu-west-1", aws_access_key_id="test", aws_secret_access_key="test")
existing = [b["Name"] for b in s3.list_buckets().get("Buckets", [])]
if EXPORT_BUCKET not in existing:
    s3.create_bucket(Bucket=EXPORT_BUCKET, CreateBucketConfiguration={"LocationConstraint": "eu-west-1"})
key = export_appointments(s3, EXPORT_BUCKET, 3, store.APPOINTMENTS, datetime.date.today().isoformat())
print(f"Uploaded s3://{EXPORT_BUCKET}/{key}")
print("Check it yourself:  aws --endpoint-url http://localhost:4566 s3 ls s3://%s --recursive" % EXPORT_BUCKET)
