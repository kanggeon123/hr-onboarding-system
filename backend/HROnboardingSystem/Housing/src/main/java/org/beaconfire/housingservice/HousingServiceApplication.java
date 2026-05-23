package org.beaconfire.housingservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@SpringBootApplication
@EnableMethodSecurity
public class HousingServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(HousingServiceApplication.class, args);
	}
}