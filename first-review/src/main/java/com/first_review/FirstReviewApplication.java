package com.first_review;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@ComponentScan(basePackages = {
		"com.first_review",
		"com.emlis.common"
})
@EnableJpaRepositories(basePackages = {
		"com.first_review.repository",
		"com.emlis.common.repository"
})
@EntityScan(basePackages = {
		"com.first_review.model",
		"com.emlis.common.model"
})
public class FirstReviewApplication {

	public static void main(String[] args) {
		SpringApplication.run(FirstReviewApplication.class, args);
	}

}

