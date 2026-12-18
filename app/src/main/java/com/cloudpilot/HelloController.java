package com.cloudpilot;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class HelloController {

    private final FailureSimulator simulator;
    private final String version;

    public HelloController(
            FailureSimulator simulator,
            @Value("${app.version}") String version) {
        this.simulator = simulator;
        this.version = version;
    }

    @GetMapping("/hello")
    public Map<String, String> hello() {
        simulator.simulate();
        return Map.of(
                "message", "Hello from CloudPilot",
                "version", version);
    }

    @GetMapping("/version")
    public Map<String, String> version() {
        return Map.of("version", version);
    }
}
