package com.middleman;

import org.springframework.boot.SpringApplication;

public class TestMiddlemanApplication {

	public static void main(String[] args) {
		SpringApplication.from(MiddlemanApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
