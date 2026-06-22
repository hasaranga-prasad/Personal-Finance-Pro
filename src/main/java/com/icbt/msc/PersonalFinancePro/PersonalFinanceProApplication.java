package com.icbt.msc.PersonalFinancePro;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class PersonalFinanceProApplication {

	public static void main(String[] args) {
		SpringApplication.run(PersonalFinanceProApplication.class, args);
	}



}
