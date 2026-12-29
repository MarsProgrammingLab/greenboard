package com.mars.greenboard;

import org.springframework.boot.SpringApplication;

public class TestGreenboardApplication {

	public static void main(String[] args) {
		SpringApplication.from(GreenboardApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
