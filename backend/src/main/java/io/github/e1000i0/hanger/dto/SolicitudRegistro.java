package io.github.e1000i0.hanger.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.CodePointLength;

public record SolicitudRegistro(
		@NotBlank @CodePointLength(max = 50) String nombreUsuario,
		@NotBlank @Email @CodePointLength(max = 120) String email,
		@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
		@NotBlank @CodePointLength(min = 15, max = 128) String contrasena) {

	@Override
	public String toString() {
		return "SolicitudRegistro[]";
	}
}
