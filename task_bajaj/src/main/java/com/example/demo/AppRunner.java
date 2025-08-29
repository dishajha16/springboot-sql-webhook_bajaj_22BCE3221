// src/main/java/com/example/app/AppRunner.java
package com.example.demo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class AppRunner implements CommandLineRunner {
    private final ChallengeService challengeService;

    public AppRunner(ChallengeService challengeService) {
        this.challengeService = challengeService;
    }

    @Override
    public void run(String... args) throws Exception {
        challengeService.runFlow();
    }
}
