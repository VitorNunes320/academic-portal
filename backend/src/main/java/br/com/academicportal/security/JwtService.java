package br.com.academicportal.security;

import br.com.academicportal.config.JwtProperties;
import br.com.academicportal.domain.entity.AppUser;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {

    private static final Logger log = LoggerFactory.getLogger(JwtService.class);

    public static final String CLAIM_ROLE = "role";
    public static final String CLAIM_TYPE = "type";
    public static final String TYPE_ACCESS = "access";
    public static final String TYPE_REFRESH = "refresh";

    private final JwtProperties props;
    private final SecretKey signingKey;

    public JwtService(JwtProperties props) {
        this.props = props;
        if (props.secret() == null || props.secret().isBlank()) {
            log.warn("JWT_SECRET is not set; generating an ephemeral HS256 signing key for this session.");
            this.signingKey = Jwts.SIG.HS256.key().build();
        } else {
            byte[] keyBytes;
            try {
                keyBytes = Decoders.BASE64.decode(props.secret());
                if (keyBytes.length < 32) {
                    keyBytes = props.secret().getBytes(StandardCharsets.UTF_8);
                }
            } catch (IllegalArgumentException ex) {
                keyBytes = props.secret().getBytes(StandardCharsets.UTF_8);
            }
            this.signingKey = Keys.hmacShaKeyFor(keyBytes);
        }
    }

    public String generateAccessToken(AppUser user) {
        return buildToken(user, TYPE_ACCESS, props.accessTokenExpirationMs());
    }

    public String generateRefreshToken(AppUser user) {
        return buildToken(user, TYPE_REFRESH, props.refreshTokenExpirationMs());
    }

    public long getAccessTokenExpirationSeconds() {
        return props.accessTokenExpirationMs() / 1000;
    }

    private String buildToken(AppUser user, String tokenType, long expirationMs) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expirationMs);
        return Jwts.builder()
                .subject(user.getEmail())
                .claim(CLAIM_ROLE, user.getRole().name())
                .claim(CLAIM_TYPE, tokenType)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(signingKey)
                .compact();
    }

    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean isValidAccessToken(String token) {
        try {
            Claims claims = parseToken(token);
            return TYPE_ACCESS.equals(claims.get(CLAIM_TYPE, String.class));
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public boolean isValidRefreshToken(String token) {
        try {
            Claims claims = parseToken(token);
            return TYPE_REFRESH.equals(claims.get(CLAIM_TYPE, String.class));
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }
}
