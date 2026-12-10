package com.example.foro.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.example.foro.model.Comentario;
import com.example.foro.security.JwtUserPrincipal;
import com.example.foro.service.ComentarioService;

@ExtendWith(MockitoExtension.class)
class ComentariosControllerTest {

	@Mock
	private ComentarioService comentarioService;

	@InjectMocks
	private ComentariosController controller;

	private MockMvc mockMvc;
	private Comentario comentario;
	private UsernamePasswordAuthenticationToken userAuth;
	private UsernamePasswordAuthenticationToken adminAuth;

	@BeforeEach
	void setUp() {
		mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
		comentario = new Comentario();
		comentario.setId(5L);
		comentario.setContenido("Hola");
		comentario.setUsuarioId(2L);

		JwtUserPrincipal user = new JwtUserPrincipal(2L, "juan@foro.cl", "USUARIO");
		userAuth = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
		JwtUserPrincipal admin = new JwtUserPrincipal(1L, "admin@foro.cl", "ADMIN");
		adminAuth = new UsernamePasswordAuthenticationToken(admin, null, admin.getAuthorities());
	}

	@Test
	void getByIdOkAndNotFound() throws Exception {
		when(comentarioService.getById(5L)).thenReturn(comentario);
		mockMvc.perform(get("/comentarios/5")).andExpect(status().isOk());

		when(comentarioService.getById(99L)).thenReturn(null);
		mockMvc.perform(get("/comentarios/99")).andExpect(status().isNotFound());
	}

	@Test
	void createOkAndBadRequest() throws Exception {
		when(comentarioService.create(any(), eq(2L))).thenReturn(comentario);
		mockMvc.perform(post("/comentarios").principal(userAuth).contentType(APPLICATION_JSON)
						.content("{\"contenido\":\"Hola\",\"tema\":{\"id\":10}}"))
				.andExpect(status().isCreated());

		when(comentarioService.create(any(), eq(2L))).thenThrow(new RuntimeException("El tema es obligatorio"));
		mockMvc.perform(post("/comentarios").principal(userAuth).contentType(APPLICATION_JSON)
						.content("{\"contenido\":\"Hola\"}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").exists());
	}

	@Test
	void updateOkForbiddenNotFound() throws Exception {
		when(comentarioService.update(eq(5L), any(), eq(2L), eq(false))).thenReturn(comentario);
		mockMvc.perform(put("/comentarios/5").principal(userAuth).contentType(APPLICATION_JSON)
						.content("{\"contenido\":\"Edit\"}"))
				.andExpect(status().isOk());

		when(comentarioService.update(eq(5L), any(), eq(2L), eq(false)))
				.thenThrow(new SecurityException("No autorizado"));
		mockMvc.perform(put("/comentarios/5").principal(userAuth).contentType(APPLICATION_JSON)
						.content("{\"contenido\":\"Edit\"}"))
				.andExpect(status().isForbidden());

		when(comentarioService.update(eq(5L), any(), eq(1L), eq(true)))
				.thenThrow(new RuntimeException("Comentario no encontrado"));
		mockMvc.perform(put("/comentarios/5").principal(adminAuth).contentType(APPLICATION_JSON)
						.content("{\"contenido\":\"Edit\"}"))
				.andExpect(status().isNotFound());
	}

	@Test
	void deleteOkForbiddenNotFound() throws Exception {
		mockMvc.perform(delete("/comentarios/5").principal(userAuth)).andExpect(status().isNoContent());

		doThrow(new SecurityException("No")).when(comentarioService).delete(5L, 2L, false);
		mockMvc.perform(delete("/comentarios/5").principal(userAuth)).andExpect(status().isForbidden());

		doThrow(new RuntimeException("missing")).when(comentarioService).delete(5L, 1L, true);
		mockMvc.perform(delete("/comentarios/5").principal(adminAuth)).andExpect(status().isNotFound());
	}
}
