package com.viamatica.caja.infrastructure.persistence;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaRepositories(basePackages = "com.viamatica.caja.infrastructure.persistence.jpa", repositoryBaseClass = NoPhysicalDeleteRepository.class)
public class PersistenceJpaConfig {
}
