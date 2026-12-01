import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public final class WebhookSignature {

    private static final String SIGNATURE_PREFIX = "sha256=";
    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final long TIMESTAMP_TOLERANCE_SECONDS = 300;

    private WebhookSignature() {
    }

    /**
     * Verify a webhook signature and reject stale requests. Needs Java 17+.
     *
     * @param secret The auth token of the webhook
     * @param rawBody The request body, as received
     * @param signatureHeader The value of X-Webhook-Signature
     * @param timestampHeader The value of X-Webhook-Timestamp
     * @return True if the request comes from Barestho
     */
    public static boolean verify(String secret, byte[] rawBody, String signatureHeader, String timestampHeader)
            throws GeneralSecurityException {
        long timestamp;
        try {
            timestamp = Long.parseLong(timestampHeader);
        } catch (NumberFormatException exception) {
            return false;
        }
        if (Math.abs(Instant.now().getEpochSecond() - timestamp) > TIMESTAMP_TOLERANCE_SECONDS) {
            return false;
        }

        Mac mac = Mac.getInstance(HMAC_ALGORITHM);
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM));
        mac.update((timestampHeader + ".").getBytes(StandardCharsets.UTF_8));
        String expected = SIGNATURE_PREFIX + HexFormat.of().formatHex(mac.doFinal(rawBody));

        return signatureHeader != null && MessageDigest.isEqual(
            expected.getBytes(StandardCharsets.UTF_8),
            signatureHeader.getBytes(StandardCharsets.UTF_8)
        );
    }
}
