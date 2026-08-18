package org.example.session04_ex01;

import java.util.Arrays;
import java.util.Map;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/incident")
public class SystemConfigController {

    private final Environment environment;
    private final ChatModel chatModel;

    public SystemConfigController(Environment environment, ChatModel chatModel) {
        this.environment = environment;
        this.chatModel = chatModel;
    }

    @GetMapping("/config")
    public Map<String, Object> config() {
        String provider = environment.getProperty("spring.ai.model.chat", "unknown");

        return Map.of(
                "applicationName", environment.getProperty("spring.application.name", "unknown"),
                "activeProfiles", Arrays.asList(environment.getActiveProfiles()),
                "llmProvider", provider,
                "llmModel", resolveModelName(provider),
                "chatModelBean", chatModel.getClass().getSimpleName());
    }

    private String resolveModelName(String provider) {
        return switch (provider) {
            case "ollama" -> environment.getProperty("spring.ai.ollama.chat.model", "unknown");
            case "openai" -> environment.getProperty("spring.ai.openai.chat.model", "unknown");
            default -> "unknown";
        };
    }
}
