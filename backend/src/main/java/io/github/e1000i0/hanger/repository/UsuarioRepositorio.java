package io.github.e1000i0.hanger.repository;

import java.util.Objects;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import io.github.e1000i0.hanger.entity.Usuario;

@Repository
public class UsuarioRepositorio {

	private final JdbcClient jdbc;

	public UsuarioRepositorio(JdbcClient jdbc) {
		this.jdbc = jdbc;
	}

	public long crear(String nombreUsuario, String email, String hashContrasena) {
		var clave = new GeneratedKeyHolder();
		jdbc.sql("""
				INSERT INTO usuarios (username, email, password_hash)
				VALUES (:nombreUsuario, :email, :hashContrasena)
				""")
				.param("nombreUsuario", nombreUsuario)
				.param("email", email)
				.param("hashContrasena", hashContrasena)
				.update(clave, "id_usuario");
		return Objects.requireNonNull(clave.getKey(), "MySQL no devolvió el id del usuario").longValue();
	}

	public Optional<Usuario> buscarPorEmail(String email) {
		return jdbc.sql("""
				SELECT id_usuario, username, email, password_hash
				FROM usuarios
				WHERE email = :email
				""")
				.param("email", email)
				.query((fila, numeroFila) -> new Usuario(
						fila.getLong("id_usuario"),
						fila.getString("username"),
						fila.getString("email"),
						fila.getString("password_hash")))
				.optional();
	}
}
