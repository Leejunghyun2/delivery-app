package com.example.deliveryapp.global.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.example.deliveryapp.user.domain.Role;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtProvider {

	private final SecretKey key;
	private final long accessTokenValidityMillis;

	public JwtProvider(
			@Value("${jwt.secret}") String secret,
			@Value("${jwt.access-token-validity-seconds}") long accessTokenValiditySeconds) {
		this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
		this.accessTokenValidityMillis = accessTokenValiditySeconds * 1000;
	}

	public String createAccessToken(Long userId, Role role) {
		Date now = new Date();
		Date expiration = new Date(now.getTime() + accessTokenValidityMillis);

		return Jwts.builder()
				.subject(String.valueOf(userId))
				.claim("role", role.name())
				.issuedAt(now)
				.expiration(expiration)
				.signWith(key)
				.compact();
	}

	public Claims parseClaims(String token) {
		return Jwts.parser()
				.verifyWith(key)
				.build()
				.parseSignedClaims(token)
				.getPayload();
	}

	public long getAccessTokenValiditySeconds() {
		return accessTokenValidityMillis / 1000;
	}
	
}
