package ra.edu.Bai1.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ra.edu.Bai1.employee.entity.Employee;
import ra.edu.Bai1.employee.entity.Role;
import ra.edu.Bai1.employee.entity.TokenType;

@Service
public class JwtService {
    private final Key key;
    private final long accessExpirationMs;
    private final long refreshExpirationMs;

    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.access-token-expiration-ms}") long accessExpirationMs,
                      @Value("${app.jwt.refresh-token-expiration-ms}") long refreshExpirationMs) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessExpirationMs = accessExpirationMs;
        this.refreshExpirationMs = refreshExpirationMs;
    }

    public String generateAccessToken(Employee employee) {
        List<String> roles = employee.getRoles().stream().map(Role::getName).collect(Collectors.toList());
        return buildToken(employee, roles, TokenType.ACCESS, accessExpirationMs);
    }

    public String generateRefreshToken(Employee employee) {
        return buildToken(employee, List.of("REFRESH"), TokenType.REFRESH, refreshExpirationMs);
    }

    private String buildToken(Employee employee, List<String> roles, TokenType tokenType, long expirationMs) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(employee.getUsername())
                .claim("roles", roles)
                .claim("tokenType", tokenType.name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusMillis(expirationMs)))
                .signWith((SecretKey) key)
                .compact();
    }

    public Claims parseClaims(String token) {
        return Jwts.parser().verifyWith((SecretKey) key).build().parseSignedClaims(token).getPayload();
    }

    public boolean isTokenValid(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    public String extractUsername(String token) {
        return parseClaims(token).getSubject();
    }

    public String extractTokenType(String token) {
        Object value = parseClaims(token).get("tokenType");
        return value == null ? null : value.toString();
    }
}
