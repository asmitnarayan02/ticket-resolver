package com.example.ticket_resolver;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class TickekResolverApplication {

	private static final Logger logger = LoggerFactory.getLogger(TickekResolverApplication.class);

	public static void main(String[] args) {
		SpringApplication.run(TickekResolverApplication.class, args);
		logger.info("========================================");
		logger.info("Ticket Resolver Application Started!");
		logger.info("Swagger UI available at: http://localhost:3000/swagger-ui.html");
		logger.info("H2 Console available at: http://localhost:3000/h2-console");
		logger.info("========================================");
	}

}
