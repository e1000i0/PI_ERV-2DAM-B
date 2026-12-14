package io.github.e1000i0.hanger.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration(proxyBeanMethods = false)
class ConfiguracionContrasenas {

	@Bean
	PasswordEncoder codificadorContrasenas() {
		// Argon2id con 19 MiB, dos iteraciones y un grado de paralelismo (OWASP).
		return new Argon2PasswordEncoder(16, 32, 1, 19 * 1024, 2);
	}
}
