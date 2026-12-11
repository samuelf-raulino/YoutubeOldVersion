package com.example.demo;

import java.sql.SQLException;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class KronosApplication {

	public static void main(String[] args) throws SQLException {
		Database.createTableChannel();
		SpringApplication.run(KronosApplication.class, args);
	}

}
