package io.github.e1000i0.hanger.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import io.github.e1000i0.hanger.repository.UsuarioRepositorio;

@Service
public class RegistroUsuarioServicio {

	private final UsuarioRepositorio usuarios;
	private final PasswordEncoder codificadorContrasenas;

	public RegistroUsuarioServicio(UsuarioRepositorio usuarios, PasswordEncoder codificadorContrasenas) {
		this.usuarios = usuarios;
		this.codificadorContrasenas = codificadorContrasenas;
	}

	public long registrar(String nombreUsuario, String email, String contrasena) {
		String hashContrasena = codificadorContrasenas.encode(contrasena);
		return usuarios.crear(nombreUsuario.strip(), email, hashContrasena);
	}
}
