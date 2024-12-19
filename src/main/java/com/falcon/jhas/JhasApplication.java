package com.falcon.jhas;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.core.env.Environment;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@SpringBootApplication
@EnableMongoRepositories
public class JhasApplication {

	private static final Logger log = LoggerFactory.getLogger(JhasApplication.class);

	private final Environment env;

    public JhasApplication(Environment env) {
        this.env = env;
    }

    public static void main(String[] args) {
		SpringApplication.run(JhasApplication.class, args);
	}

	@PostConstruct
	public void afterConstruction() {
		String profiles = String.join(",", env.getActiveProfiles());
		log.info("The following profiles are active: {}", profiles);
	}

}
