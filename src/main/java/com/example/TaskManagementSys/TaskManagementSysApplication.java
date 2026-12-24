package com.example.TaskManagementSys;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class TaskManagementSysApplication {
//main method
	public static void main(String[] args) {
		SpringApplication.run(TaskManagementSysApplication.class, args);
	}

}
