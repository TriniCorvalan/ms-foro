package com.example.foro.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.web.cors.CorsConfigurationSource;

@ExtendWith(MockitoExtension.class)
class SecurityConfigTest {

	@Mock
	private JwtAuthenticationFilter jwtAuthenticationFilter;

	@InjectMocks
	private SecurityConfig securityConfig;

	@Test
	void authenticationEntryPointWritesUnauthorizedJson() throws Exception {
		AuthenticationEntryPoint entryPoint = securityConfig.authenticationEntryPoint();
		MockHttpServletResponse response = new MockHttpServletResponse();
		entryPoint.commence(new MockHttpServletRequest(), response,
				new org.springframework.security.core.AuthenticationException("x") {
				});
		assertEquals(401, response.getStatus());
		assertTrue(response.getContentAsString().contains("No autenticado"));
	}

	@Test
	void accessDeniedHandlerWritesForbiddenJson() throws Exception {
		AccessDeniedHandler handler = securityConfig.accessDeniedHandler();
		MockHttpServletResponse response = new MockHttpServletResponse();
		handler.handle(new MockHttpServletRequest(), response,
				new org.springframework.security.access.AccessDeniedException("x"));
		assertEquals(403, response.getStatus());
		assertTrue(response.getContentAsString().contains("Acceso denegado"));
	}

	@Test
	void corsConfigurationSourceAllowsPatterns() {
		CorsConfigurationSource source = securityConfig.corsConfigurationSource();
		assertNotNull(source.getCorsConfiguration(new MockHttpServletRequest()));
	}
}
