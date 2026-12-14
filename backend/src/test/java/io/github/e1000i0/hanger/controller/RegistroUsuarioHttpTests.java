package io.github.e1000i0.hanger.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.context.jdbc.Sql.ExecutionPhase.BEFORE_TEST_CLASS;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import io.github.e1000i0.hanger.repository.UsuarioRepositorio;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
		properties = "spring.datasource.url=jdbc:h2:mem:registro;MODE=MySQL")
@ActiveProfiles("test")
@Sql(scripts = "/usuarios-test.sql", executionPhase = BEFORE_TEST_CLASS)
class RegistroUsuarioHttpTests {

	private static final String CONTRASENA = "frase de prueba larga";

	@LocalServerPort
	private int puerto;

	@Autowired
	private UsuarioRepositorio usuarios;

	@Autowired
	private PasswordEncoder codificadorContrasenas;

	@Test
	void registraUnUsuarioConUnaContrasenaUnicodeYLarga() throws Exception {
		String contrasena = "ñ🔑".repeat(64);
		var respuesta = registrar("  alta  ", "alta@example.test", contrasena);

		assertThat(respuesta.statusCode()).isEqualTo(201);
		var usuario = usuarios.buscarPorEmail("alta@example.test").orElseThrow();
		assertThat(respuesta.body()).isEqualTo("{\"id\":" + usuario.id() + "}");
		assertThat(usuario.nombreUsuario()).isEqualTo("alta");
		assertThat(usuario.hashContrasena()).startsWith("$argon2id$");
		assertThat(codificadorContrasenas.matches(contrasena, usuario.hashContrasena())).isTrue();
	}

	@Test
	void devuelveConflictoSiSeRepiteElNombreOElCorreo() throws Exception {
		assertThat(registrar("duplicado", "original@example.test", CONTRASENA).statusCode()).isEqualTo(201);

		var nombreRepetido = registrar(" duplicado ", "distinto@example.test", CONTRASENA);
		var correoRepetido = registrar("distinto", "original@example.test", CONTRASENA);

		assertThat(nombreRepetido.statusCode()).isEqualTo(409);
		assertThat(correoRepetido.statusCode()).isEqualTo(409);
		assertThat(usuarios.buscarPorEmail("distinto@example.test")).isEmpty();
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"{}",
			"""
			{"nombreUsuario":" ","email":"invalido@example.test","contrasena":"frase de prueba larga"}
			""",
			"""
			{"nombreUsuario":"invalido","email":"sin-arroba","contrasena":"frase de prueba larga"}
			""",
			"""
			{"nombreUsuario":"invalido","email":"invalido@example.test","contrasena":"clave-corta"}
			"""
	})
	void devuelveErrorDeValidacionSinExponerLosValores(String cuerpo) throws Exception {
		var respuesta = enviar(cuerpo);

		assertThat(respuesta.statusCode()).isEqualTo(400);
		assertThat(respuesta.body()).contains("\"campos\"")
				.doesNotContain(CONTRASENA, "clave-corta", "sin-arroba", "invalido@example.test");
		assertThat(usuarios.buscarPorEmail("invalido@example.test")).isEmpty();
	}

	@Test
	void rechazaUnaContrasenaDeMasDe128Caracteres() throws Exception {
		var respuesta = registrar("larga", "larga@example.test", "ñ".repeat(129));

		assertThat(respuesta.statusCode()).isEqualTo(400);
		assertThat(respuesta.body()).contains("\"campos\":[\"contrasena\"]");
		assertThat(usuarios.buscarPorEmail("larga@example.test")).isEmpty();
	}

	@Test
	void devuelveErrorSiElJsonEstaIncompleto() throws Exception {
		var respuesta = enviar("{\"contrasena\":\"sin-cerrar");

		assertThat(respuesta.statusCode()).isEqualTo(400);
		assertThat(respuesta.body()).doesNotContain("sin-cerrar");
	}

	private HttpResponse<String> registrar(String nombre, String email, String contrasena) throws Exception {
		return enviar("""
				{"nombreUsuario":"%s","email":"%s","contrasena":"%s"}
				""".formatted(nombre, email, contrasena));
	}

	private HttpResponse<String> enviar(String cuerpo) throws Exception {
		var peticion = HttpRequest.newBuilder(URI.create("http://localhost:" + puerto + "/api/auth/registro"))
				.header("Content-Type", "application/json")
				.POST(HttpRequest.BodyPublishers.ofString(cuerpo))
				.build();
		try (var cliente = HttpClient.newHttpClient()) {
			return cliente.send(peticion, HttpResponse.BodyHandlers.ofString());
		}
	}
}
