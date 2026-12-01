package webhook

import (
	"crypto/hmac"
	"crypto/sha256"
	"encoding/hex"
	"strconv"
	"time"
)

const (
	signaturePrefix           = "sha256="
	timestampToleranceSeconds = 300
	decimalBase               = 10
	int64BitSize              = 64
)

// VerifySignature verifies a webhook signature and rejects stale requests.
//
// secret is the auth token of the webhook, rawBody the request body as received
// (io.ReadAll(r.Body)), signatureHeader the value of X-Webhook-Signature and
// timestampHeader the value of X-Webhook-Timestamp. It returns true if the
// request comes from Barestho.
func VerifySignature(secret string, rawBody []byte, signatureHeader, timestampHeader string) bool {
	timestamp, err := strconv.ParseInt(timestampHeader, decimalBase, int64BitSize)
	if err != nil {
		return false
	}
	age := time.Now().Unix() - timestamp
	if age > timestampToleranceSeconds || age < -timestampToleranceSeconds {
		return false
	}

	mac := hmac.New(sha256.New, []byte(secret))
	mac.Write([]byte(timestampHeader + "."))
	mac.Write(rawBody)
	expected := signaturePrefix + hex.EncodeToString(mac.Sum(nil))

	return hmac.Equal([]byte(expected), []byte(signatureHeader))
}
