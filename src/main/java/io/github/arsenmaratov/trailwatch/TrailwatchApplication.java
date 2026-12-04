package io.github.arsenmaratov.trailwatch;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class TrailwatchApplication {

	public static void main(String[] args) {
		SpringApplication.run(TrailwatchApplication.class, args);
		System.out.println("HelloWorld");
	}

}
