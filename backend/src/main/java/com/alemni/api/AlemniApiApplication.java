package com.alemni.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.Order;

@SpringBootApplication
public class AlemniApiApplication {

 @Bean @Order(2) ApplicationRunner seedLearningContent(com.alemni.api.config.LearningContentSeeder seeder){return args->seeder.seed();}

	public static void main(String[] args) {
		SpringApplication.run(AlemniApiApplication.class, args);
	}

}
