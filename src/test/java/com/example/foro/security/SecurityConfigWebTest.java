package com.example.foro.security;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.foro.controller.CategoriasController;
import com.example.foro.model.Categoria;
import com.example.foro.service.CategoriaService;

@WebMvcTest(controllers = CategoriasController.class)
@Import({ SecurityConfig.class, JwtService.class, JwtAuthenticationFilter.class })
@TestPropertySource(properties = {
		"jwt.secret=ForoJwtSecretKey2026DuocFullstackIIIExp1Semana2Segura"
})
class SecurityConfigWebTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private CategoriaService categoriaService;

	@Test
	void publicGetCategoriasAllowed() throws Exception {
		when(categoriaService.getAll()).thenReturn(List.of());
		mockMvc.perform(get("/categorias")).andExpect(status().isOk());
	}

	@Test
	void postCategoriaRequiresAuth() throws Exception {
		mockMvc.perform(post("/categorias")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"nombre\":\"X\",\"descripcion\":\"Y\"}"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.error").exists());
	}

	@Test
	void postCategoriaForbiddenForUsuario() throws Exception {
		mockMvc.perform(post("/categorias")
						.with(user("juan").roles("USUARIO"))
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"nombre\":\"X\",\"descripcion\":\"Y\"}"))
				.andExpect(status().isForbidden());
	}

	@Test
	void postCategoriaAllowedForAdmin() throws Exception {
		Categoria cat = new Categoria();
		cat.setId(1L);
		cat.setNombre("X");
		when(categoriaService.create(org.mockito.ArgumentMatchers.any())).thenReturn(cat);

		mockMvc.perform(post("/categorias")
						.with(user("admin").roles("ADMIN"))
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"nombre\":\"X\",\"descripcion\":\"Y\"}"))
				.andExpect(status().isCreated());
	}

	@Test
	void optionsIsPermitted() throws Exception {
		mockMvc.perform(options("/categorias")).andExpect(status().isOk());
	}
}
