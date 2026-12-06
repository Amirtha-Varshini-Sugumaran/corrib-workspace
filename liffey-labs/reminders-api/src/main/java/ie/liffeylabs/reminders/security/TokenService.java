package ie.liffeylabs.reminders.security;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.core.type.TypeReference;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.stereotype.Service;

@Service
public class TokenService {

    /** Sorted keys, so the same payload always gives the same JSON. */
    public static final ObjectMapper JSON = new ObjectMapper()
            .enable(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

    /** Hex HMAC-SHA256 of body with secret. Written for you. */
    static String hmacHex(String body, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            StringBuilder sb = new StringBuilder();
            for (byte b : mac.doFinal(body.getBytes(StandardCharsets.UTF_8))) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    /** LL-52: base64url (no padding) of JSON.writeValueAsString(payload), then "." and hmacHex of that part. */
    public String sign(Map<String, Object> payload, String secret) {
        try {
            String body = Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(JSON.writeValueAsBytes(payload));
            return body + "." + hmacHex(body, secret);
        } catch (Exception e) {
            throw new IllegalArgumentException("Payload is not JSON-serialisable", e);
        }
    }

    /**
     * LL-52: the payload map if the signature is valid, otherwise null
     * (also null for a malformed token). Compare signatures with MessageDigest.isEqual.
     */
    public Map<String, Object> verify(String token, String secret) {
        if (token == null) {
            return null;
        }
        String[] parts = token.split("\\.", -1);
        if (parts.length != 2) {
            return null;
        }
        byte[] expected = hmacHex(parts[0], secret).getBytes(StandardCharsets.UTF_8);
        if (!MessageDigest.isEqual(expected, parts[1].getBytes(StandardCharsets.UTF_8))) {
            return null;
        }
        try {
            return JSON.readValue(Base64.getUrlDecoder().decode(parts[0]), new TypeReference<Map<String, Object>>() {});
        } catch (Exception e) {
            return null;
        }
    }
}
