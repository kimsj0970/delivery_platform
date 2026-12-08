package lib.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lib.entity.Role;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

/**
 * JWT 발급(member-server)과 검증(gateway-server)에 같이 쓴다.
 * 각 서버의 설정 클래스에서 @Bean으로 등록한다.
 */
@Slf4j
public class JwtTokenProvider {

    public static final String TYPE_ACCESS = "access";
    public static final String TYPE_REFRESH = "refresh";

    @Value("${custom.jwt.exp-time.access}")
    private long accessTokenTime;

    @Getter
    @Value("${custom.jwt.exp-time.refresh}")
    private long refreshTokenTime;

    @Value("${custom.jwt.secrets.appkey}")
    private String appkey;

    private SecretKey getSecretKey() {
        return Keys.hmacShaKeyFor(appkey.getBytes(StandardCharsets.UTF_8));
    }

    public String issueAccessToken(UUID id, Role role) {
        return issueToken(id, role, accessTokenTime, TYPE_ACCESS);
    }

    public String issueRefreshToken(UUID id, Role role) {
        return issueToken(id, role, refreshTokenTime, TYPE_REFRESH);
    }

    private String issueToken(UUID id, Role role, long expTime, String type) {
        Date now = new Date();
        return Jwts.builder()
                .subject(id.toString())
                .claim("role", role.name())
                .claim("type", type)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expTime))
                .signWith(getSecretKey(), Jwts.SIG.HS256)
                .compact();
    }

    public boolean validate(String token) {
        try {
            Jwts.parser()
                    .verifyWith(getSecretKey())
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (ExpiredJwtException e) {
            log.debug("토큰 만료: {}", maskToken(token));
        } catch (JwtException | IllegalArgumentException e) {
            log.warn("잘못된 토큰: {}", e.getMessage());
        }
        return false;
    }

    public TokenBody parseJwt(String token) {
        Jws<Claims> parsed = Jwts.parser()
                .verifyWith(getSecretKey())
                .build()
                .parseSignedClaims(token);

        Claims claims = parsed.getPayload();
        return new TokenBody(
                UUID.fromString(claims.getSubject()),
                Role.valueOf(claims.get("role", String.class)),
                claims.get("type", String.class)
        );
    }

    public String maskToken(String token) {
        if (token == null || token.length() < 10) return "(short token)";
        return token.substring(0, 10) + "...(masked)";
    }
}
