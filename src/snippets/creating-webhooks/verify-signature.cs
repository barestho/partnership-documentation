using System;
using System.Security.Cryptography;
using System.Text;

public static class WebhookSignature
{
    private const string SignaturePrefix = "sha256=";
    private const long TimestampToleranceSeconds = 300;

    /// <summary>Verify a webhook signature and reject stale requests. Needs .NET 6+.</summary>
    /// <param name="secret">The auth token of the webhook</param>
    /// <param name="rawBody">The request body, as received</param>
    /// <param name="signatureHeader">The value of X-Webhook-Signature</param>
    /// <param name="timestampHeader">The value of X-Webhook-Timestamp</param>
    /// <returns>True if the request comes from Barestho</returns>
    public static bool Verify(string secret, byte[] rawBody, string signatureHeader, string timestampHeader)
    {
        if (!long.TryParse(timestampHeader, out var timestamp))
        {
            return false;
        }
        if (Math.Abs(DateTimeOffset.UtcNow.ToUnixTimeSeconds() - timestamp) > TimestampToleranceSeconds)
        {
            return false;
        }

        var prefix = Encoding.UTF8.GetBytes(timestampHeader + ".");
        var message = new byte[prefix.Length + rawBody.Length];
        prefix.CopyTo(message, 0);
        rawBody.CopyTo(message, prefix.Length);

        var digest = HMACSHA256.HashData(Encoding.UTF8.GetBytes(secret), message);
        var expected = SignaturePrefix + Convert.ToHexString(digest).ToLowerInvariant();

        return signatureHeader != null && CryptographicOperations.FixedTimeEquals(
            Encoding.UTF8.GetBytes(expected),
            Encoding.UTF8.GetBytes(signatureHeader)
        );
    }
}
