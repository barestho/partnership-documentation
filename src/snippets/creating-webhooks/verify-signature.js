const crypto = require("crypto");

const SIGNATURE_PREFIX = "sha256=";
const TIMESTAMP_TOLERANCE_SECONDS = 300;

/**
 * Verify a webhook signature and reject stale requests.
 * @param {string} secret The auth token of the webhook
 * @param {Buffer} rawBody The request body, as received
 * @param {string} signatureHeader The value of X-Webhook-Signature
 * @param {string} timestampHeader The value of X-Webhook-Timestamp
 * @returns {boolean} True if the request comes from Barestho
 */
function verifySignature(secret, rawBody, signatureHeader, timestampHeader) {
    const age = Math.abs(Date.now() / 1000 - Number(timestampHeader));
    if (age > TIMESTAMP_TOLERANCE_SECONDS) {
        return false;
    }

    const message = Buffer.concat([Buffer.from(timestampHeader + "."), rawBody]);
    const expected = SIGNATURE_PREFIX + crypto.createHmac("sha256", secret).update(message).digest("hex");

    return expected.length === signatureHeader.length
        && crypto.timingSafeEqual(Buffer.from(expected), Buffer.from(signatureHeader));
}
