package com.example.foro.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;

import javax.crypto.SecretKey;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

class JwtServiceTest {

	private static final String SECRET = "ForoJwtSecretKey2026DuocFullstackIIIExp1Semana2Segura";

	private JwtService jwtService;
	private SecretKey signingKey;

	@BeforeEach
	void setUp() {
		jwtService = new JwtService();
		ReflectionTestUtils.setField(jwtService, "secret", SECRET);
		signingKey = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
	}

	@Test
	void extractsClaimsFromValidToken() {
		String token = token("admin@foro.cl", 1L, "ADMIN", hoursFromNow(1));
		assertEquals("admin@foro.cl", jwtService.extractEmail(token));
		assertEquals(1L, jwtService.extractUserId(token));
		assertEquals("ADMIN", jwtService.extractRol(token));
		assertTrue(jwtService.isTokenValid(token));
	}

	@Test
	void extractUserIdSupportsIntegerClaim() {
		String token = Jwts.builder()
				.subject("a@foro.cl")
				.claims(Map.of("uid", 7, "rol", "USUARIO"))
				.expiration(hoursFromNow(1))
				.signWith(signingKey)
				.compact();
		assertEquals(7L, jwtService.extractUserId(token));
	}

	@Test
	void extractUserIdSupportsLongClaim() {
		long uid = 3_000_000_000L;
		String token = Jwts.builder()
				.subject("a@foro.cl")
				.claims(Map.of("uid", uid, "rol", "USUARIO"))
				.expiration(hoursFromNow(1))
				.signWith(signingKey)
				.compact();
		assertEquals(uid, jwtService.extractUserId(token));
	}

	@Test
	void extractUserIdSupportsStringClaim() {
		String token = Jwts.builder()
				.subject("a@foro.cl")
				.claims(Map.of("uid", "42", "rol", "USUARIO"))
				.expiration(hoursFromNow(1))
				.signWith(signingKey)
				.compact();
		assertEquals(42L, jwtService.extractUserId(token));
	}

	@Test
	void isTokenValidReturnsFalseForExpiredAndMalformed() {
		String expired = token("a@foro.cl", 1L, "ADMIN", hoursFromNow(-1));
		assertFalse(jwtService.isTokenValid(expired));
		assertFalse(jwtService.isTokenValid("not-a-jwt"));
	}

	@Test
	void extractEmailThrowsForInvalidToken() {
		assertThrows(Exception.class, () -> jwtService.extractEmail("broken"));
	}

	private String token(String email, Long uid, String rol, Date expiration) {
		return Jwts.builder()
				.subject(email)
				.claims(Map.of("uid", uid, "rol", rol))
				.expiration(expiration)
				.signWith(signingKey)
				.compact();
	}

	private Date hoursFromNow(int hours) {
		return new Date(System.currentTimeMillis() + hours * 3_600_000L);
	}
}
