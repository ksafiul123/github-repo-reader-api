package com.safi.githubreporeader;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class GithubRepoReaderApplication {
    public static void main(String[] args) {
        SpringApplication.run(GithubRepoReaderApplication.class, args);
    }
}
