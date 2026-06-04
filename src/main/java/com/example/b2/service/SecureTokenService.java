package com.example.b2.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Service;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.concurrent.TimeUnit;

@Service
public class SecureTokenService {

    private final SecretKey SECRET_KEY;
    private final long ACCESS_TOKEN_EXPIRATION_MS = TimeUnit.MINUTES.toMillis(15);

    public SecureTokenService() {
        String envSecret = System.getenv("JWT_SECRET_KEY");
        String defaultSecret = "chuoi-bi-mat-sieu-cap-vip-pro-e-commerce-b2-2026-fallback-key";
        String secretString = (envSecret != null && envSecret.length() >= 32) ? envSecret : defaultSecret;
        this.SECRET_KEY = Keys.hmacShaKeyFor(secretString.getBytes(StandardCharsets.UTF_8));
    }

    public String generateAccessToken(String username) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + ACCESS_TOKEN_EXPIRATION_MS);

        return Jwts.builder()
                .subject(username)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(SECRET_KEY)
                .compact();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parser().verifyWith(SECRET_KEY).build().parseSignedClaims(token);
            return true;
        } catch (Exception e) {
            System.out.println("Loi xac thuc Token: " + e.getMessage());
            return false;
        }
    }

    public static void main(String[] args) throws InterruptedException {
        SecureTokenService service = new SecureTokenService();
        String validToken = service.generateAccessToken("testUser");

        System.out.println("=== 1. TEST TOKEN HOP LE ===");
        System.out.println("Valid Token: " + validToken);
        System.out.println("Xac thuc: " + service.validateToken(validToken));

        System.out.println("\n=== 2. HACKER TAN CONG (Sai Secret Key) ===");
        String badSecretKeyString = "DayLaMotChuoiBiMatCuaKeTanCongRatDaiNhungSaiHoanToan32Byte";
        SecretKey attackerKey = Keys.hmacShaKeyFor(badSecretKeyString.getBytes(StandardCharsets.UTF_8));

        String forgedToken = Jwts.builder()
                .subject("admin")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + TimeUnit.DAYS.toMillis(30)))
                .signWith(attackerKey)
                .compact();

        System.out.println("Forged Token: " + forgedToken);
        System.out.println("Xac thuc Forged Token (Phai ra false): " + service.validateToken(forgedToken));

        System.out.println("\n=== 3. CHUNG MINH HAN 15 PHUT ===");
        Claims claims = Jwts.parser().verifyWith(service.SECRET_KEY).build().parseSignedClaims(validToken).getPayload();
        long durationMs = claims.getExpiration().getTime() - claims.getIssuedAt().getTime();
        long durationMinutes = TimeUnit.MILLISECONDS.toMinutes(durationMs);

        if (durationMinutes == 15) {
            System.out.println("TEST PASSED: Token het han dung 15 phut.");
        }

        System.out.println("\n=== 4. TEST TOKEN HET HAN THUC TE ===");
        SecureTokenService fastService = new SecureTokenService() {
            @Override
            public String generateAccessToken(String user) {
                return Jwts.builder()
                        .subject(user)
                        .issuedAt(new Date())
                        .expiration(new Date(System.currentTimeMillis() + 1000))
                        .signWith(super.SECRET_KEY)
                        .compact();
            }
        };

        String fastToken = fastService.generateAccessToken("testUser");
        System.out.println("Doi 2 giay de token het han...");
        Thread.sleep(2000);
        System.out.println("Xac thuc sau 2 giay (Phai ra false): " + fastService.validateToken(fastToken));
    }
}