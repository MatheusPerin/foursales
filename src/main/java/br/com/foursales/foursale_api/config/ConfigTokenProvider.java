package br.com.foursales.foursale_api.config;

import java.security.spec.KeySpec;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class ConfigTokenProvider {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private Long expiration;

    @Value("${spring.application.name}")
    private String project;

    private SecretKey generateSecret() throws Exception {        
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        KeySpec spec = new PBEKeySpec(secret.toCharArray(), project.getBytes(), 1000, 256);
    
        return Keys.hmacShaKeyFor(factory.generateSecret(spec).getEncoded());
    }

    public String createRefreshToken(String value) throws Exception {
        return createToken(value, new Date(), Date.from(LocalDateTime.now().plusMinutes(expiration * 2).atZone(ZoneId.systemDefault()).toInstant()));
    }

    public String createToken(String value) throws Exception {
        return createToken(value, new Date(), Date.from(LocalDateTime.now().plusMinutes(expiration).atZone(ZoneId.systemDefault()).toInstant()));
    }

    private String createToken(String value, Date startAt, Date endAt) throws Exception {
        return Jwts.builder()
            .setSubject(value)
            .setIssuedAt(startAt)
            .setExpiration(endAt)
            .signWith(generateSecret())
            .compact();
    }

    public String getValueByToken(String token) throws Exception {
        return Jwts.parserBuilder()
            .setSigningKey(generateSecret())
            .build()
            .parseClaimsJws(token)
            .getBody()
            .getSubject();
    }

}
