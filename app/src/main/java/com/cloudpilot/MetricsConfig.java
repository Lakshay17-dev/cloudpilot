package com.cloudpilot;

import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.binder.MeterBinder;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MetricsConfig {

    @Bean
    public MeterBinder appInfoMetric(
            @Value("${app.version}") String version) {
        return registry -> Gauge.builder(
                        "cloudpilot_app_info", () -> 1)
                .description("Identifies the running application version")
                .tag("version", version)
                .register(registry);
    }
}
