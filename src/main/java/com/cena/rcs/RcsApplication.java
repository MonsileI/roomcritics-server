package com.cena.rcs;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@EnableJpaAuditing
@SpringBootApplication
public class RcsApplication {

	public static void main(String[] args) {
		SpringApplication.run(RcsApplication.class, args);
	}

}
