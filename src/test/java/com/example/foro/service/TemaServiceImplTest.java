package com.example.foro.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.foro.model.Categoria;
import com.example.foro.model.EstadoContenido;
import com.example.foro.model.Tema;
import com.example.foro.repository.CategoriaRepository;
import com.example.foro.repository.TemaRepository;

@ExtendWith(MockitoExtension.class)
class TemaServiceImplTest {

	@Mock
	private TemaRepository temaRepository;

	@Mock
	private CategoriaRepository categoriaRepository;

	@InjectMocks
	private TemaServiceImpl service;

	private Categoria categoria;
	private Tema tema;

	@BeforeEach
	void setUp() {
		categoria = new Categoria();
		categoria.setId(1L);
		categoria.setNombre("Tecnología");

		tema = new Tema();
		tema.setId(1L);
		tema.setTitulo("Mejores IDEs");
		tema.setContenido("Contenido");
		tema.setUsuarioId(2L);
		tema.setCategoria(categoria);
		tema.setEstado(EstadoContenido.ACTIVO);
	}

	@Test
	void buscarTrimsOrNullsQuery() {
		when(temaRepository.buscar(1L, "IDE")).thenReturn(List.of(tema));
		assertEquals(1, service.buscar(1L, "  IDE  ").size());
		verify(temaRepository).buscar(1L, "IDE");

		when(temaRepository.buscar(eq(1L), isNull())).thenReturn(List.of());
		service.buscar(1L, "   ");
		verify(temaRepository).buscar(1L, null);

		service.buscar(1L, null);
		verify(temaRepository, org.mockito.Mockito.atLeastOnce()).buscar(1L, null);
	}

	@Test
	void getByIdFoundMissingBaneado() {
		when(temaRepository.findById(1L)).thenReturn(Optional.of(tema));
		assertEquals(tema, service.getById(1L));

		when(temaRepository.findById(99L)).thenReturn(Optional.empty());
		assertNull(service.getById(99L));

		tema.setEstado(EstadoContenido.BANEADO);
		when(temaRepository.findById(1L)).thenReturn(Optional.of(tema));
		assertNull(service.getById(1L));
	}

	@Test
	void createPersistsWithUsuarioId() {
		Tema request = new Tema();
		request.setTitulo("Nuevo");
		request.setContenido("Body");
		request.setCategoria(categoria);

		when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
		when(temaRepository.save(any(Tema.class))).thenAnswer(inv -> {
			Tema t = inv.getArgument(0);
			t.setId(10L);
			return t;
		});

		Tema created = service.create(request, 2L);
		assertEquals(2L, created.getUsuarioId());
		assertEquals("Nuevo", created.getTitulo());
	}

	@Test
	void createRequiresCategoria() {
		assertThrows(RuntimeException.class, () -> service.create(new Tema(), 2L));
		Tema request = new Tema();
		request.setCategoria(new Categoria());
		assertThrows(RuntimeException.class, () -> service.create(request, 2L));
	}

	@Test
	void createWhenCategoriaMissingThrows() {
		Tema request = new Tema();
		request.setCategoria(categoria);
		when(categoriaRepository.findById(1L)).thenReturn(Optional.empty());
		assertThrows(RuntimeException.class, () -> service.create(request, 2L));
	}

	@Test
	void updateByOwnerAndAdminWithPartialFields() {
		when(temaRepository.findById(1L)).thenReturn(Optional.of(tema));
		when(temaRepository.save(any(Tema.class))).thenAnswer(inv -> inv.getArgument(0));

		Tema cambios = new Tema();
		cambios.setTitulo("Editado");
		assertEquals("Editado", service.update(1L, cambios, 2L, false).getTitulo());

		Tema cambios2 = new Tema();
		cambios2.setContenido("Body2");
		Categoria other = new Categoria();
		other.setId(2L);
		other.setNombre("Gaming");
		cambios2.setCategoria(other);
		when(categoriaRepository.findById(2L)).thenReturn(Optional.of(other));
		Tema updated = service.update(1L, cambios2, 99L, true);
		assertEquals("Body2", updated.getContenido());
		assertEquals("Gaming", updated.getCategoria().getNombre());
	}

	@Test
	void updateSkipsNullFieldsAndCategoriaWithoutId() {
		when(temaRepository.findById(1L)).thenReturn(Optional.of(tema));
		when(temaRepository.save(any(Tema.class))).thenAnswer(inv -> inv.getArgument(0));

		Tema cambios = new Tema();
		cambios.setCategoria(new Categoria());
		Tema updated = service.update(1L, cambios, 2L, false);
		assertEquals("Mejores IDEs", updated.getTitulo());
	}

	@Test
	void updateFailures() {
		when(temaRepository.findById(99L)).thenReturn(Optional.empty());
		assertThrows(RuntimeException.class, () -> service.update(99L, new Tema(), 2L, true));

		tema.setEstado(EstadoContenido.BANEADO);
		when(temaRepository.findById(1L)).thenReturn(Optional.of(tema));
		assertThrows(RuntimeException.class, () -> service.update(1L, new Tema(), 2L, true));

		tema.setEstado(EstadoContenido.ACTIVO);
		when(temaRepository.findById(1L)).thenReturn(Optional.of(tema));
		assertThrows(SecurityException.class, () -> service.update(1L, new Tema(), 99L, false));
		verify(temaRepository, never()).save(any());

		Tema cambios = new Tema();
		Categoria other = new Categoria();
		other.setId(9L);
		cambios.setCategoria(other);
		when(categoriaRepository.findById(9L)).thenReturn(Optional.empty());
		assertThrows(RuntimeException.class, () -> service.update(1L, cambios, 2L, true));
	}

	@Test
	void deleteMatrix() {
		when(temaRepository.findById(1L)).thenReturn(Optional.of(tema));
		service.delete(1L, 2L, false);
		verify(temaRepository).deleteById(1L);

		tema.setEstado(EstadoContenido.BANEADO);
		when(temaRepository.findById(1L)).thenReturn(Optional.of(tema));
		service.delete(1L, 99L, true);
		verify(temaRepository, org.mockito.Mockito.times(2)).deleteById(1L);

		when(temaRepository.findById(1L)).thenReturn(Optional.of(tema));
		assertThrows(RuntimeException.class, () -> service.delete(1L, 2L, false));

		tema.setEstado(EstadoContenido.ACTIVO);
		when(temaRepository.findById(1L)).thenReturn(Optional.of(tema));
		assertThrows(SecurityException.class, () -> service.delete(1L, 99L, false));

		when(temaRepository.findById(99L)).thenReturn(Optional.empty());
		assertThrows(RuntimeException.class, () -> service.delete(99L, 2L, true));
	}
}
