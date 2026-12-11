package com.viamatica.caja;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.data.jpa.autoconfigure.DataJpaRepositoriesAutoConfiguration;

@SpringBootApplication(exclude = DataJpaRepositoriesAutoConfiguration.class)
public class CajaApplication {

	public static void main(String[] args) {
		SpringApplication.run(CajaApplication.class, args);
	}

}
