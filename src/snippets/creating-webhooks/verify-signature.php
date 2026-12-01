<?php

const SIGNATURE_PREFIX = 'sha256=';
const TIMESTAMP_TOLERANCE_SECONDS = 300;

/**
 * Verify a webhook signature and reject stale requests. Needs PHP 7.4+.
 *
 * @param string $secret The auth token of the webhook
 * @param string $rawBody The request body, as received: file_get_contents('php://input')
 * @param string|null $signatureHeader The value of X-Webhook-Signature
 * @param string|null $timestampHeader The value of X-Webhook-Timestamp
 * @return bool True if the request comes from Barestho
 */
function verifySignature(string $secret, string $rawBody, ?string $signatureHeader, ?string $timestampHeader): bool
{
    if ($signatureHeader === null || $timestampHeader === null || !ctype_digit($timestampHeader)) {
        return false;
    }
    if (abs(time() - (int) $timestampHeader) > TIMESTAMP_TOLERANCE_SECONDS) {
        return false;
    }

    $expected = SIGNATURE_PREFIX . hash_hmac('sha256', $timestampHeader . '.' . $rawBody, $secret);

    return hash_equals($expected, $signatureHeader);
}
