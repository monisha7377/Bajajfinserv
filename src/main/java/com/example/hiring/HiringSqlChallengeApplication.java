package com.example.hiring;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
public class HiringSqlChallengeApplication {

    public static void main(String[] args) {
        SpringApplication.run(HiringSqlChallengeApplication.class, args);
    }

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    // Runs automatically when app starts
    @Bean
    public CommandLineRunner commandLineRunner(HiringChallengeService service) {
        return args -> service.runChallenge();
    }
}
