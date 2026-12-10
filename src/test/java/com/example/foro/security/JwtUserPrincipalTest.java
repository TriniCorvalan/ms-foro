package com.example.foro.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class JwtUserPrincipalTest {

	@Test
	void mapsFieldsAndAuthorities() {
		JwtUserPrincipal principal = new JwtUserPrincipal(2L, "juan@foro.cl", "USUARIO");
		assertEquals(2L, principal.getId());
		assertEquals("juan@foro.cl", principal.getEmail());
		assertEquals("juan@foro.cl", principal.getUsername());
		assertEquals("USUARIO", principal.getRol());
		assertEquals("", principal.getPassword());
		assertEquals("ROLE_USUARIO", principal.getAuthorities().iterator().next().getAuthority());
		assertTrue(principal.isAccountNonExpired());
		assertTrue(principal.isAccountNonLocked());
		assertTrue(principal.isCredentialsNonExpired());
		assertTrue(principal.isEnabled());
	}
}
