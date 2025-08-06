package com.ZaiCode;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class ZaiCodeApplication {

	public static void main(String[] args) {
		SpringApplication.run(ZaiCodeApplication.class, args);
	}

}
