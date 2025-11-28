package com.learning.concurrency_core.resource;

import com.learning.concurrency_core.dto.response.Response;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthCheck {

    @GetMapping("/")
    public Response<String> getStatus() {
        return new Response<>("Service is UP & Running", HttpStatus.OK);
    }
}
