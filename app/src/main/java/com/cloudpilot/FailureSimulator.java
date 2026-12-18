package com.cloudpilot;

import java.util.concurrent.ThreadLocalRandom;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class FailureSimulator {

    private final int errorRate;
    private final long delayMs;

    public FailureSimulator(
            @Value("${app.error-rate}") int errorRate,
            @Value("${app.delay-ms}") long delayMs) {
        this.errorRate = Math.max(0, Math.min(100, errorRate));
        this.delayMs = Math.max(0, delayMs);
    }

    public void simulate() {
        if (delayMs > 0) {
            try {
                Thread.sleep(delayMs);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException(
                        "Request simulation interrupted", exception);
            }
        }

        if (errorRate > 0 &&
                ThreadLocalRandom.current().nextInt(100) < errorRate) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Simulated failure");
        }
    }
}
