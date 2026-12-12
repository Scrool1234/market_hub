package com.example.market_hub.auth.security;

import com.example.market_hub.auth.dto.AuthDTO;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;

@Slf4j
@Service
public class JwtService {

    @Value("${app.security.token}")
    private String secret;

    public AuthDTO generateAuthDTO(String email) {
        String accessToken = generateAccessToken(email);
        String refreshToken = generateRefreshToken(email);
        return new AuthDTO(accessToken, refreshToken);
    }

    public AuthDTO refreshToken(String refreshToken) {

        String email = getEmailFromToken(refreshToken);

        String accessToken = generateAccessToken(email);
        String newRefreshToken = generateRefreshToken(email);
        return new AuthDTO(accessToken, newRefreshToken);
    }

    public String generateAccessToken(String email) {
        return Jwts.builder()
                .claim("email", email)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + 720000))
                .signWith(getSignIn(secret))
                .compact();
    }

    public String generateRefreshToken(String email) {
        return Jwts.builder()
                .claim("email", email)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + 720000 * 24 * 7))
                .signWith(getSignIn(secret))
                .compact();
    }

    public boolean validateJwtToken(String token) {

        try {
            Jwts.parserBuilder()
                    .setSigningKey(getSignIn(secret)).build()
                    .parseClaimsJws(token)
                    .getBody()
                    .get("email", String.class);

            return true;

        } catch (SecurityException ex) {
            log.error("Invalid JWT signature: {}", ex.getMessage());
        } catch (ExpiredJwtException ex) {
            log.error("JWT token is expired: {}", ex.getMessage());
        } catch (ClaimJwtException ex) {
            log.error("JWT claims string is empty: {}", ex.getMessage());
        } catch (MalformedJwtException ex) {
            log.error("Invalid JWT token: {}", ex.getMessage());
        } catch (JwtException ex) {
            log.error("Other JWT exception");
        }

        return false;
    }

    public String getEmailFromToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSignIn(secret)).build()
                .parseClaimsJws(token)
                .getBody().get("email").toString();
    }

    private SecretKey getSignIn(String secret) {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
    }

}
