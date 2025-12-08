package ua.com.profitsoft.springrest;

import org.springframework.boot.SpringApplication;

public class TestSpringRestApiApplication {

	public static void main(String[] args) {
		SpringApplication.from(SpringRestApiApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
