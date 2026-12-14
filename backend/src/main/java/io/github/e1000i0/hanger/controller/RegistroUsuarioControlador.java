package io.github.e1000i0.hanger.controller;

import jakarta.validation.Valid;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.github.e1000i0.hanger.dto.SolicitudRegistro;
import io.github.e1000i0.hanger.dto.UsuarioRegistrado;
import io.github.e1000i0.hanger.service.RegistroUsuarioServicio;

@RestController
@RequestMapping("/api/auth")
public class RegistroUsuarioControlador {

	private final RegistroUsuarioServicio registro;

	public RegistroUsuarioControlador(RegistroUsuarioServicio registro) {
		this.registro = registro;
	}

	@PostMapping(path = "/registro", consumes = MediaType.APPLICATION_JSON_VALUE)
	@ResponseStatus(HttpStatus.CREATED)
	public UsuarioRegistrado registrar(@Valid @RequestBody SolicitudRegistro solicitud) {
		return new UsuarioRegistrado(registro.registrar(
				solicitud.nombreUsuario(), solicitud.email(), solicitud.contrasena()));
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	ProblemDetail datosInvalidos(MethodArgumentNotValidException error) {
		var problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Revisa los datos del registro.");
		problema.setProperty("campos", error.getFieldErrors().stream()
				.map(campo -> campo.getField()).distinct().sorted().toList());
		return problema;
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	ProblemDetail cuerpoInvalido() {
		return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Envía un objeto JSON válido.");
	}

	@ExceptionHandler(DuplicateKeyException.class)
	ProblemDetail usuarioDuplicado() {
		return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "El nombre de usuario o el correo ya está en uso.");
	}
}
