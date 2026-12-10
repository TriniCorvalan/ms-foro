package com.example.foro.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Constructor;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

class SecurityUtilsTest {

	@AfterEach
	void tearDown() {
		SecurityContextHolder.clearContext();
	}

	@Test
	void privateConstructorIsInvocable() throws Exception {
		Constructor<SecurityUtils> ctor = SecurityUtils.class.getDeclaredConstructor();
		ctor.setAccessible(true);
		assertTrue(ctor.newInstance() instanceof SecurityUtils);
	}

	@Test
	void currentUserReturnsNullWithoutAuth() {
		assertNull(SecurityUtils.currentUser());
	}

	@Test
	void currentUserReturnsNullForNonJwtPrincipal() {
		SecurityContextHolder.getContext().setAuthentication(
				new UsernamePasswordAuthenticationToken("anon", null, java.util.List.of()));
		assertNull(SecurityUtils.currentUser());
	}

	@Test
	void currentUserReturnsPrincipal() {
		JwtUserPrincipal principal = new JwtUserPrincipal(2L, "juan@foro.cl", "USUARIO");
		SecurityContextHolder.getContext().setAuthentication(
				new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
		assertEquals(principal, SecurityUtils.currentUser());
	}

	@Test
	void isAdminFalseWhenNullOrUsuario() {
		assertFalse(SecurityUtils.isAdmin(null));
		JwtUserPrincipal user = new JwtUserPrincipal(2L, "juan@foro.cl", "USUARIO");
		var auth = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
		assertFalse(SecurityUtils.isAdmin(auth));
	}

	@Test
	void isAdminTrueForAdmin() {
		JwtUserPrincipal admin = new JwtUserPrincipal(1L, "admin@foro.cl", "ADMIN");
		var auth = new UsernamePasswordAuthenticationToken(admin, null, admin.getAuthorities());
		assertTrue(SecurityUtils.isAdmin(auth));
	}
}
