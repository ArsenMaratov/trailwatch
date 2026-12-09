package io.github.arsenmaratov.trailwatch;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class TrailwatchApplication {

	public static void main(String[] args) {
		SpringApplication.run(TrailwatchApplication.class, args);
	}

}
