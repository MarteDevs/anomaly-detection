package com.iotmonitor.soap;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class AnomalyDetectionSoapApplication {

	public static void main(String[] args) {
		SpringApplication.run(AnomalyDetectionSoapApplication.class, args);
	}

}
