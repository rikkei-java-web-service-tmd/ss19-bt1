package com.re.accesstoken_expiration;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;

public class TokenServiceTest {

    @Test
    public void testTokenExpirationIs15Minutes() {
        TokenService tokenService = new TokenService();
        String token = tokenService.generateAccessToken("testUser");
        
        Claims claims = Jwts.parser()
                .setSigningKey("superSecretKey")
                .parseClaimsJws(token)
                .getBody();
                
        long issuedAt = claims.getIssuedAt().getTime();
        long expiration = claims.getExpiration().getTime();
        
        long diffInMs = expiration - issuedAt;
        
        // Assert the difference is exactly 15 minutes in milliseconds
        assertEquals(15 * 60 * 1000, diffInMs, "Access Token should expire exactly 15 minutes after issue time");
        
        // Assert validation is successful for a newly generated token
        assertTrue(tokenService.validateToken(token), "Newly generated token should be valid");
    }
}
