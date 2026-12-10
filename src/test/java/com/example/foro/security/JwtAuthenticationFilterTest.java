package com.example.foro.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import jakarta.servlet.ServletException;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

	@Mock
	private JwtService jwtService;

	@InjectMocks
	private JwtAuthenticationFilter filter;

	private MockHttpServletRequest request;
	private MockHttpServletResponse response;
	private MockFilterChain filterChain;

	@BeforeEach
	void setUp() {
		request = new MockHttpServletRequest();
		response = new MockHttpServletResponse();
		filterChain = new MockFilterChain();
		SecurityContextHolder.clearContext();
	}

	@AfterEach
	void tearDown() {
		SecurityContextHolder.clearContext();
	}

	@Test
	void continuesWithoutAuthWhenHeaderMissing() throws Exception {
		filter.doFilterInternal(request, response, filterChain);
		assertNull(SecurityContextHolder.getContext().getAuthentication());
		verify(jwtService, never()).isTokenValid(anyString());
	}

	@Test
	void continuesWithoutAuthWhenNotBearer() throws Exception {
		request.addHeader("Authorization", "Basic x");
		filter.doFilterInternal(request, response, filterChain);
		assertNull(SecurityContextHolder.getContext().getAuthentication());
	}

	@Test
	void setsAuthenticationWhenTokenValid() throws Exception {
		request.addHeader("Authorization", "Bearer tok");
		when(jwtService.isTokenValid("tok")).thenReturn(true);
		when(jwtService.extractUserId("tok")).thenReturn(2L);
		when(jwtService.extractEmail("tok")).thenReturn("juan@foro.cl");
		when(jwtService.extractRol("tok")).thenReturn("USUARIO");

		filter.doFilterInternal(request, response, filterChain);

		JwtUserPrincipal principal =
				(JwtUserPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
		assertEquals(2L, principal.getId());
		assertEquals("juan@foro.cl", principal.getEmail());
	}

	@Test
	void doesNotOverwriteExistingAuthentication() throws Exception {
		request.addHeader("Authorization", "Bearer tok");
		when(jwtService.isTokenValid("tok")).thenReturn(true);
		SecurityContextHolder.getContext().setAuthentication(
				new UsernamePasswordAuthenticationToken("already", null, java.util.List.of()));

		filter.doFilterInternal(request, response, filterChain);

		assertEquals("already", SecurityContextHolder.getContext().getAuthentication().getPrincipal());
		verify(jwtService, never()).extractEmail(anyString());
	}

	@Test
	void skipsWhenTokenInvalid() throws Exception {
		request.addHeader("Authorization", "Bearer tok");
		when(jwtService.isTokenValid("tok")).thenReturn(false);

		filter.doFilterInternal(request, response, filterChain);

		assertNull(SecurityContextHolder.getContext().getAuthentication());
	}

	@Test
	void clearsContextWhenProcessingFails() throws Exception {
		request.addHeader("Authorization", "Bearer tok");
		when(jwtService.isTokenValid("tok")).thenThrow(new RuntimeException("bad"));

		filter.doFilterInternal(request, response, filterChain);

		assertNull(SecurityContextHolder.getContext().getAuthentication());
	}
}
