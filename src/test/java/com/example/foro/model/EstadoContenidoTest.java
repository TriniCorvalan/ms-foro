package com.example.foro.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Constructor;

import org.junit.jupiter.api.Test;

class EstadoContenidoTest {

	@Test
	void constantsAndPrivateConstructor() throws Exception {
		assertEquals("ACTIVO", EstadoContenido.ACTIVO);
		assertEquals("BANEADO", EstadoContenido.BANEADO);
		Constructor<EstadoContenido> ctor = EstadoContenido.class.getDeclaredConstructor();
		ctor.setAccessible(true);
		assertTrue(ctor.newInstance() instanceof EstadoContenido);
	}
}
