package com.commerceteam.admin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@EnableJpaAuditing
@SpringBootApplication
public class CommerceTeamApplication {

    public static void main(String[] args) {
        SpringApplication.run(CommerceTeamApplication.class, args);
    }

}
