package com.example.accountbook.security;

import com.example.accountbook.common.BizException;
import com.example.accountbook.common.ErrorCode;
import com.example.accountbook.entity.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtUtil {

    private static final String HMAC_SHA256 = "HmacSHA256";
    private static final String HEADER = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";

    private final ObjectMapper objectMapper;
    private final String secret;
    private final long expireHours;

    public JwtUtil(ObjectMapper objectMapper,
                   @Value("${app.jwt.secret}") String secret,
                   @Value("${app.jwt.expire-hours}") long expireHours) {
        this.objectMapper = objectMapper;
        this.secret = secret;
        this.expireHours = expireHours;
    }

    public TokenResult generate(User user) {
        long expireAt = Instant.now().plusSeconds(expireHours * 3600).toEpochMilli();
        JwtClaims claims = new JwtClaims();
        claims.setUserId(user.getId());
        claims.setUsername(user.getUsername());
        claims.setTokenVersion(user.getTokenVersion() == null ? 0 : user.getTokenVersion());
        claims.setExpireAt(expireAt);

        try {
            String header = base64Url(HEADER.getBytes(StandardCharsets.UTF_8));
            String payload = base64Url(objectMapper.writeValueAsBytes(claims));
            String signature = sign(header + "." + payload);
            return new TokenResult(header + "." + payload + "." + signature, expireAt);
        } catch (Exception e) {
            throw new BizException(ErrorCode.SYSTEM_ERROR, "Token 生成失败");
        }
    }

    public JwtClaims parse(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) {
                throw new BizException(ErrorCode.UNAUTHORIZED, "Token 格式错误");
            }
            String expectedSignature = sign(parts[0] + "." + parts[1]);
            if (!constantTimeEquals(expectedSignature, parts[2])) {
                throw new BizException(ErrorCode.UNAUTHORIZED, "Token 签名无效");
            }

            byte[] payload = Base64.getUrlDecoder().decode(parts[1]);
            JwtClaims claims = objectMapper.readValue(payload, JwtClaims.class);
            if (claims.getExpireAt() == null || claims.getExpireAt() < Instant.now().toEpochMilli()) {
                throw new BizException(ErrorCode.UNAUTHORIZED, "登录已过期，请重新登录");
            }
            return claims;
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            throw new BizException(ErrorCode.UNAUTHORIZED, "Token 无效");
        }
    }

    private String sign(String value) throws Exception {
        Mac mac = Mac.getInstance(HMAC_SHA256);
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_SHA256));
        return base64Url(mac.doFinal(value.getBytes(StandardCharsets.UTF_8)));
    }

    private String base64Url(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private boolean constantTimeEquals(String expected, String actual) {
        byte[] expectedBytes = expected.getBytes(StandardCharsets.UTF_8);
        byte[] actualBytes = actual.getBytes(StandardCharsets.UTF_8);
        if (expectedBytes.length != actualBytes.length) {
            return false;
        }
        int result = 0;
        for (int i = 0; i < expectedBytes.length; i++) {
            result |= expectedBytes[i] ^ actualBytes[i];
        }
        return result == 0;
    }

    public record TokenResult(String token, Long expireAt) {
    }
}
