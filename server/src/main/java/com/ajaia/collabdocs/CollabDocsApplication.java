package com.ajaia.collabdocs;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class CollabDocsApplication {
    public static void main(String[] args) {
        SpringApplication.run(CollabDocsApplication.class, args);
    }
}
