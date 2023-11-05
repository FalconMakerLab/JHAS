package com.falcon.jhas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@SpringBootApplication
@EnableMongoRepositories
public class JhasApplication {

	public static void main(String[] args) {
		SpringApplication.run(JhasApplication.class, args);
	}

}
