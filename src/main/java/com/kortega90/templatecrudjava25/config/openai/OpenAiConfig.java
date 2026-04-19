package com.kortega90.templatecrudjava25.config.openai;

import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
@ConditionalOnProperty(prefix = "openai.api", name = "enabled", havingValue = "true")
public class OpenAiConfig {

    private final OpenAiProperties properties;

    public OpenAiConfig(OpenAiProperties properties) {
        this.properties = properties;
    }

    @Bean
    public OpenAIClient openAIClient() {
        return OpenAIOkHttpClient.builder()
                .apiKey(properties.getApiKey())
                .timeout(Duration.ofSeconds(50))
                .build();
    }
}
