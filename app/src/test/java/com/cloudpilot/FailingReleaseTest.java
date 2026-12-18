package com.cloudpilot;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {
        "app.version=v2",
        "app.error-rate=100",
        "app.delay-ms=0"
})
@AutoConfigureMockMvc
class FailingReleaseTest {

    @Autowired
    MockMvc mvc;

    @Test
    void helloReturnsInternalServerErrorForFailingRelease() throws Exception {
        mvc.perform(get("/api/hello"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void versionEndpointStillIdentifiesFailingRelease() throws Exception {
        mvc.perform(get("/api/version"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value("v2"));
    }
}
