require "openssl"

SIGNATURE_PREFIX = "sha256="
TIMESTAMP_TOLERANCE_SECONDS = 300
DECIMAL_BASE = 10

# Verify a webhook signature and reject stale requests. Needs Ruby 3.0+.
#
# @param secret [String] The auth token of the webhook
# @param raw_body [String] The request body, as received (e.g. request.raw_post in Rails)
# @param signature_header [String] The value of X-Webhook-Signature
# @param timestamp_header [String] The value of X-Webhook-Timestamp
# @return [Boolean] True if the request comes from Barestho
def verify_signature(secret, raw_body, signature_header, timestamp_header)
  timestamp = Integer(timestamp_header, DECIMAL_BASE, exception: false)
  return false if timestamp.nil? || signature_header.nil?
  return false if (Time.now.to_i - timestamp).abs > TIMESTAMP_TOLERANCE_SECONDS

  message = "#{timestamp_header}.".b + raw_body.b
  expected = SIGNATURE_PREFIX + OpenSSL::HMAC.hexdigest("SHA256", secret, message)

  OpenSSL.secure_compare(expected, signature_header)
end
