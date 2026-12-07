package com.example.knowledgebase.config;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @GetMapping("/security-test/protected")
    public String protectedEndpoint() {
        return "Authenticated successfully";
    }
}
