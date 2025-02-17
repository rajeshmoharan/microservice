package org.rajesh.inventeryservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class InventeryServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(InventeryServiceApplication.class, args);
	}

}
