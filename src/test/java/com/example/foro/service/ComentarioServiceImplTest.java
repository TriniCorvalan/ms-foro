package com.example.foro.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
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

import com.example.foro.model.Comentario;
import com.example.foro.model.EstadoContenido;
import com.example.foro.model.Tema;
import com.example.foro.repository.ComentarioRepository;
import com.example.foro.repository.TemaRepository;

@ExtendWith(MockitoExtension.class)
class ComentarioServiceImplTest {

	@Mock
	private ComentarioRepository comentarioRepository;

	@Mock
	private TemaRepository temaRepository;

	@InjectMocks
	private ComentarioServiceImpl service;

	private Tema tema;
	private Comentario comentario;

	@BeforeEach
	void setUp() {
		tema = new Tema();
		tema.setId(10L);
		tema.setEstado(EstadoContenido.ACTIVO);

		comentario = new Comentario();
		comentario.setId(5L);
		comentario.setContenido("Hola");
		comentario.setUsuarioId(2L);
		comentario.setTema(tema);
		comentario.setEstado(EstadoContenido.ACTIVO);
	}

	@Test
	void getByTemaIdDelegates() {
		when(comentarioRepository.findByTemaIdAndEstadoOrderByFechaCreacionAsc(10L, EstadoContenido.ACTIVO))
				.thenReturn(List.of(comentario));
		assertEquals(1, service.getByTemaId(10L).size());
	}

	@Test
	void getByIdFoundAndBaneadoAndMissing() {
		when(comentarioRepository.findById(5L)).thenReturn(Optional.of(comentario));
		assertEquals(comentario, service.getById(5L));

		comentario.setEstado(EstadoContenido.BANEADO);
		assertNull(service.getById(5L));

		when(comentarioRepository.findById(99L)).thenReturn(Optional.empty());
		assertNull(service.getById(99L));
	}

	@Test
	void createPersists() {
		Comentario request = new Comentario();
		request.setContenido("Nuevo");
		Tema ref = new Tema();
		ref.setId(10L);
		request.setTema(ref);

		when(temaRepository.findById(10L)).thenReturn(Optional.of(tema));
		when(comentarioRepository.save(any(Comentario.class))).thenAnswer(inv -> {
			Comentario c = inv.getArgument(0);
			c.setId(11L);
			return c;
		});

		Comentario created = service.create(request, 2L);
		assertEquals(2L, created.getUsuarioId());
		assertEquals("Nuevo", created.getContenido());
	}

	@Test
	void createRequiresTema() {
		assertThrows(RuntimeException.class, () -> service.create(new Comentario(), 2L));
	}

	@Test
	void createWhenTemaMissingThrows() {
		Comentario request = new Comentario();
		Tema ref = new Tema();
		ref.setId(99L);
		request.setTema(ref);
		when(temaRepository.findById(99L)).thenReturn(Optional.empty());
		assertThrows(RuntimeException.class, () -> service.create(request, 2L));
	}

	@Test
	void createWhenTemaBaneadoThrows() {
		tema.setEstado(EstadoContenido.BANEADO);
		Comentario request = new Comentario();
		Tema ref = new Tema();
		ref.setId(10L);
		request.setTema(ref);
		when(temaRepository.findById(10L)).thenReturn(Optional.of(tema));
		assertThrows(RuntimeException.class, () -> service.create(request, 2L));
	}

	@Test
	void updateByOwnerAndAdmin() {
		when(comentarioRepository.findById(5L)).thenReturn(Optional.of(comentario));
		when(comentarioRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

		Comentario cambios = new Comentario();
		cambios.setContenido("Edit");
		assertEquals("Edit", service.update(5L, cambios, 2L, false).getContenido());

		Comentario empty = new Comentario();
		assertEquals("Edit", service.update(5L, empty, 99L, true).getContenido());
	}

	@Test
	void updateUnauthorizedOrBaneadoOrMissing() {
		when(comentarioRepository.findById(5L)).thenReturn(Optional.of(comentario));
		assertThrows(SecurityException.class, () -> service.update(5L, new Comentario(), 99L, false));

		comentario.setEstado(EstadoContenido.BANEADO);
		assertThrows(RuntimeException.class, () -> service.update(5L, new Comentario(), 2L, true));

		when(comentarioRepository.findById(99L)).thenReturn(Optional.empty());
		assertThrows(RuntimeException.class, () -> service.update(99L, new Comentario(), 2L, true));
	}

	@Test
	void deleteMatrix() {
		when(comentarioRepository.findById(5L)).thenReturn(Optional.of(comentario));
		service.delete(5L, 2L, false);
		verify(comentarioRepository).deleteById(5L);

		comentario.setEstado(EstadoContenido.BANEADO);
		when(comentarioRepository.findById(5L)).thenReturn(Optional.of(comentario));
		service.delete(5L, 99L, true);
		verify(comentarioRepository, org.mockito.Mockito.times(2)).deleteById(5L);

		when(comentarioRepository.findById(5L)).thenReturn(Optional.of(comentario));
		assertThrows(RuntimeException.class, () -> service.delete(5L, 2L, false));

		comentario.setEstado(EstadoContenido.ACTIVO);
		when(comentarioRepository.findById(5L)).thenReturn(Optional.of(comentario));
		assertThrows(SecurityException.class, () -> service.delete(5L, 99L, false));
		verify(comentarioRepository, never()).deleteById(99L);

		when(comentarioRepository.findById(99L)).thenReturn(Optional.empty());
		assertThrows(RuntimeException.class, () -> service.delete(99L, 2L, true));
	}
}
