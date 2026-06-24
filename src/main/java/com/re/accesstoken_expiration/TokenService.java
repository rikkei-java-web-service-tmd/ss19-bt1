package com.re.accesstoken_expiration;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import java.util.Date;
import java.util.concurrent.TimeUnit;

public class TokenService {
    private final String SECRET_KEY = "superSecretKey";
    private final long ACCESS_TOKEN_EXPIRATION_MS = TimeUnit.MINUTES.toMillis(15); // 15 phút

    public String generateAccessToken(String username) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + ACCESS_TOKEN_EXPIRATION_MS);
        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(SignatureAlgorithm.HS256, SECRET_KEY)
                .compact();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parser().setSigningKey(SECRET_KEY).parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static void main(String[] args) {
        TokenService tokenService = new TokenService();
        String token = tokenService.generateAccessToken("testUser");
        
        System.out.println("Generated Token: " + token);
        
        io.jsonwebtoken.Claims claims = Jwts.parser()
                .setSigningKey("superSecretKey")
                .parseClaimsJws(token)
                .getBody();
                
        long issuedAt = claims.getIssuedAt().getTime();
        long expiration = claims.getExpiration().getTime();
        long diffInMs = expiration - issuedAt;
        
        System.out.println("Issue Time (ms): " + issuedAt);
        System.out.println("Expiration Time (ms): " + expiration);
        System.out.println("Difference (ms): " + diffInMs);
        System.out.println("Expected difference (15 mins in ms): " + (15 * 60 * 1000));
        
        if (diffInMs == 15 * 60 * 1000) {
            System.out.println("SUCCESS: Access Token is configured to expire in exactly 15 minutes.");
        } else {
            System.out.println("FAILED: Access Token expiration is incorrect.");
        }
    }
}
