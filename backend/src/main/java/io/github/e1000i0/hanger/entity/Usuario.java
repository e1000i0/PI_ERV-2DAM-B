package io.github.e1000i0.hanger.entity;

public record Usuario(long id, String nombreUsuario, String email, String hashContrasena) {

	@Override
	public String toString() {
		return "Usuario[id=" + id + "]";
	}
}
