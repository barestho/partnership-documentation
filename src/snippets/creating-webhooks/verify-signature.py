import hashlib
import hmac
import time

SIGNATURE_PREFIX = "sha256="
TIMESTAMP_TOLERANCE_SECONDS = 300

def verify_signature(secret: str, raw_body: bytes, signature_header: str, timestamp_header: str):
    """
    Verify a webhook signature and reject stale requests.

    :param secret: The auth token of the webhook
    :param raw_body: The request body, as received (bytes)
    :param signature_header: The value of X-Webhook-Signature
    :param timestamp_header: The value of X-Webhook-Timestamp
    :raises ValueError: If the timestamp is stale or the signature is invalid
    """
    if abs(time.time() - int(timestamp_header)) > TIMESTAMP_TOLERANCE_SECONDS:
        raise ValueError("Request timestamp is too old")

    message = timestamp_header.encode() + b"." + raw_body
    expected = SIGNATURE_PREFIX + hmac.new(secret.encode(), message, hashlib.sha256).hexdigest()

    if not hmac.compare_digest(expected, signature_header):
        raise ValueError("Invalid signature")
