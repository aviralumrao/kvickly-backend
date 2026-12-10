package com.kvickly;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@ConfigurationPropertiesScan
@EnableScheduling
public class KvicklyBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(KvicklyBackendApplication.class, args);
	}

}
