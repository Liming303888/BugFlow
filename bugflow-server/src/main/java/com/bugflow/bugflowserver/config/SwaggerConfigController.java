package com.bugflow.bugflowserver.config;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class SwaggerConfigController {

    @GetMapping("/v3/api-docs/swagger-config")
    public Map<String, Object> swaggerConfig() {
        return Map.of(
                "configUrl", "/v3/api-docs/swagger-config",
                "oauth2RedirectUrl", "/swagger-ui/oauth2-redirect.html",
                "url", "/v3/api-docs",
                "validatorUrl", ""
        );
    }
}
