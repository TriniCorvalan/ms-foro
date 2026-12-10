package com.example.foro.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.example.foro.model.Categoria;
import com.example.foro.model.Comentario;
import com.example.foro.model.Tema;
import com.example.foro.security.JwtUserPrincipal;
import com.example.foro.service.ComentarioService;
import com.example.foro.service.TemaService;

@ExtendWith(MockitoExtension.class)
class TemasControllerTest {

	@Mock
	private TemaService temaService;

	@Mock
	private ComentarioService comentarioService;

	@InjectMocks
	private TemasController controller;

	private MockMvc mockMvc;
	private Tema tema;
	private UsernamePasswordAuthenticationToken userAuth;
	private UsernamePasswordAuthenticationToken adminAuth;

	@BeforeEach
	void setUp() {
		mockMvc = MockMvcBuilders.standaloneSetup(controller).build();

		Categoria categoria = new Categoria();
		categoria.setId(1L);
		categoria.setNombre("Tecnología");

		tema = new Tema();
		tema.setId(1L);
		tema.setTitulo("Mejores IDEs");
		tema.setContenido("Contenido");
		tema.setUsuarioId(2L);
		tema.setCategoria(categoria);
		tema.setEstado("ACTIVO");

		JwtUserPrincipal user = new JwtUserPrincipal(2L, "juan@foro.cl", "USUARIO");
		userAuth = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
		JwtUserPrincipal admin = new JwtUserPrincipal(1L, "admin@foro.cl", "ADMIN");
		adminAuth = new UsernamePasswordAuthenticationToken(admin, null, admin.getAuthorities());
	}

	@Test
	void buscarReturnsList() throws Exception {
		when(temaService.buscar(1L, "IDE")).thenReturn(List.of(tema));
		mockMvc.perform(get("/temas").param("categoriaId", "1").param("q", "IDE"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].titulo").value("Mejores IDEs"));
	}

	@Test
	void getByIdOkAndNotFound() throws Exception {
		when(temaService.getById(1L)).thenReturn(tema);
		mockMvc.perform(get("/temas/1")).andExpect(status().isOk());

		when(temaService.getById(99L)).thenReturn(null);
		mockMvc.perform(get("/temas/99")).andExpect(status().isNotFound());
	}

	@Test
	void getComentariosOkAndNotFound() throws Exception {
		when(temaService.getById(1L)).thenReturn(tema);
		when(comentarioService.getByTemaId(1L)).thenReturn(List.of(new Comentario()));
		mockMvc.perform(get("/temas/1/comentarios")).andExpect(status().isOk());

		when(temaService.getById(99L)).thenReturn(null);
		mockMvc.perform(get("/temas/99/comentarios")).andExpect(status().isNotFound());
	}

	@Test
	void createTemaReturnsCreatedOrBadRequest() throws Exception {
		when(temaService.create(any(Tema.class), eq(2L))).thenReturn(tema);
		mockMvc.perform(post("/temas").principal(userAuth).contentType(APPLICATION_JSON)
						.content("{\"titulo\":\"Mejores IDEs\",\"contenido\":\"Contenido\",\"categoria\":{\"id\":1}}"))
				.andExpect(status().isCreated());
		verify(temaService).create(any(Tema.class), eq(2L));

		when(temaService.create(any(Tema.class), eq(2L))).thenThrow(new RuntimeException("La categoría es obligatoria"));
		mockMvc.perform(post("/temas").principal(userAuth).contentType(APPLICATION_JSON)
						.content("{\"titulo\":\"X\",\"contenido\":\"Y\"}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").exists());
	}

	@Test
	void updateOkForbiddenNotFound() throws Exception {
		when(temaService.update(eq(1L), any(), eq(2L), eq(false))).thenReturn(tema);
		mockMvc.perform(put("/temas/1").principal(userAuth).contentType(APPLICATION_JSON)
						.content("{\"titulo\":\"Edit\"}"))
				.andExpect(status().isOk());

		when(temaService.update(eq(1L), any(), eq(2L), eq(false)))
				.thenThrow(new SecurityException("No autorizado"));
		mockMvc.perform(put("/temas/1").principal(userAuth).contentType(APPLICATION_JSON)
						.content("{\"titulo\":\"Edit\"}"))
				.andExpect(status().isForbidden());

		when(temaService.update(eq(1L), any(), eq(1L), eq(true)))
				.thenThrow(new RuntimeException("Tema no encontrado"));
		mockMvc.perform(put("/temas/1").principal(adminAuth).contentType(APPLICATION_JSON)
						.content("{\"titulo\":\"Edit\"}"))
				.andExpect(status().isNotFound());
	}

	@Test
	void deleteOkForbiddenNotFound() throws Exception {
		mockMvc.perform(delete("/temas/1").principal(userAuth)).andExpect(status().isNoContent());

		doThrow(new SecurityException("No")).when(temaService).delete(1L, 2L, false);
		mockMvc.perform(delete("/temas/1").principal(userAuth)).andExpect(status().isForbidden());

		doThrow(new RuntimeException("missing")).when(temaService).delete(1L, 1L, true);
		mockMvc.perform(delete("/temas/1").principal(adminAuth)).andExpect(status().isNotFound());
	}
}
