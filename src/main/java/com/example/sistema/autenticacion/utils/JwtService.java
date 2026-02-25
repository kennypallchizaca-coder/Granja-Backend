package com.example.sistema.autenticacion.utils;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;

@Component
public class JwtService {

	private final SecretKey secretKey;
	private final long expirationMinutes;
	private final String issuer;

	public JwtService(@Value("${app.jwt.secret}") String secret,
			@Value("${app.jwt.expiration-minutes}") long expirationMinutes,
			@Value("${app.jwt.issuer}") String issuer) {
		this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
		this.expirationMinutes = expirationMinutes;
		this.issuer = issuer;
	}

	public String generateToken(String subject) {
		Instant now = Instant.now();
		Instant expiration = now.plus(expirationMinutes, ChronoUnit.MINUTES);
		return Jwts.builder()
				.setSubject(subject)
				.setIssuer(issuer)
				.setIssuedAt(Date.from(now))
				.setExpiration(Date.from(expiration))
				.signWith(secretKey, SignatureAlgorithm.HS256)
				.compact();
	}

	public String extractUsername(String token) {
		return parseClaims(token).getSubject();
	}

	public boolean isTokenValid(String token, String expectedSubject) {
		String subject = extractUsername(token);
		return subject != null && subject.equals(expectedSubject) && !isTokenExpired(token);
	}

	public Instant getExpirationInstant() {
		return Instant.now().plus(expirationMinutes, ChronoUnit.MINUTES);
	}

	private boolean isTokenExpired(String token) {
		Date expiration = parseClaims(token).getExpiration();
		return expiration.before(new Date());
	}

	private Claims parseClaims(String token) {
		return Jwts.parserBuilder()
				.setSigningKey(secretKey)
				.build()
				.parseClaimsJws(token)
				.getBody();
	}
}
