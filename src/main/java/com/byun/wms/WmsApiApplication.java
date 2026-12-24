package com.byun.wms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class WmsApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(WmsApiApplication.class, args);
	}

}
