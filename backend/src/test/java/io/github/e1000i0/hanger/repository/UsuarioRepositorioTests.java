package io.github.e1000i0.hanger.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.context.jdbc.Sql.ExecutionPhase.BEFORE_TEST_CLASS;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

import io.github.e1000i0.hanger.entity.Usuario;

@SpringBootTest
@ActiveProfiles("test")
@Sql(scripts = "/usuarios-test.sql", executionPhase = BEFORE_TEST_CLASS)
@Transactional
class UsuarioRepositorioTests {

	@Autowired
	private UsuarioRepositorio usuarios;

	@Test
	void creaUsuarioYLoRecuperaPorEmail() {
		long id = usuarios.crear("prueba", "prueba@example.test", "hash-de-prueba");

		assertThat(id).isPositive();
		assertThat(usuarios.buscarPorEmail("prueba@example.test"))
				.contains(new Usuario(id, "prueba", "prueba@example.test", "hash-de-prueba"));
	}

	@Test
	void devuelveVacioSiNoExisteElEmail() {
		assertThat(usuarios.buscarPorEmail("ausente@example.test")).isEmpty();
	}

	@Test
	void rechazaUnNombreDeUsuarioOEmailDuplicado() {
		usuarios.crear("prueba", "prueba@example.test", "hash-de-prueba");

		assertThatThrownBy(() -> usuarios.crear("prueba", "otro@example.test", "otro-hash"))
				.isInstanceOf(DuplicateKeyException.class);
		assertThatThrownBy(() -> usuarios.crear("otro", "prueba@example.test", "otro-hash"))
				.isInstanceOf(DuplicateKeyException.class);
	}
}
