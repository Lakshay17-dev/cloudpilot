package com.cloudpilot;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {
        "app.version=v1",
        "app.error-rate=0",
        "app.delay-ms=0",
        "management.prometheus.metrics.export.enabled=true"
})
@AutoConfigureMockMvc
class PrometheusEndpointTest {

    @Autowired
    MockMvc mvc;

    @Test
    void prometheusEndpointExposesVersionAndHttpMetrics() throws Exception {
        mvc.perform(get("/api/hello"))
                .andExpect(status().isOk());

        mvc.perform(get("/actuator/prometheus"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("cloudpilot_app")))
                .andExpect(content().string(containsString("http_server_requests_seconds")));
    }
}
