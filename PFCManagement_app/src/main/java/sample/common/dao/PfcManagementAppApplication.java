package sample.common.dao;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "sample")
public class PfcManagementAppApplication {

	public static void main(String[] args) {
		SpringApplication.run(PfcManagementAppApplication.class, args);
	}

}
