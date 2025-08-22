package com.result;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@ComponentScan(basePackages = {
		"com.result",
		"com.emlis.common"
})
@EnableJpaRepositories(basePackages = {
		"com.result.repository",
		"com.emlis.common.repository"
})
@EntityScan(basePackages = {
		"com.result.model",
		"com.emlis.common.model"
})
public class ResultEntryApplication {

	public static void main(String[] args) {
		SpringApplication.run(ResultEntryApplication.class, args);
	}

}




