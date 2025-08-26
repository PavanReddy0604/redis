package com.redis;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.core.env.Environment;

@SpringBootApplication
@EnableCaching
public class RedisUnderstandingApplication {

	@Autowired
	private Environment env;

	public static void main(String[] args) {
		SpringApplication.run(RedisUnderstandingApplication.class, args);
	}

}
