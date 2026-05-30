package com.codeclash.config;

import com.codeclash.service.judge.CodeJudge;
import com.codeclash.service.judge.GrokCodeJudge;
import com.codeclash.service.judge.MockCodeJudge;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JudgeConfig {

    @Bean
    public CodeJudge codeJudge(
            @Value("${judge.provider}") String provider,
            @Value("${grok.api-key:}") String apiKey,
            @Value("${grok.model:grok-2-latest}") String model,
            @Value("${grok.api-url}") String apiUrl,
            @Value("${judge.timeout-seconds:60}") int timeoutSeconds) {

        if ("grok".equalsIgnoreCase(provider)) {
            if (apiKey == null || apiKey.isBlank()) {
                throw new IllegalStateException("XAI_API_KEY must be set when judge.provider=grok");
            }
            return new GrokCodeJudge(apiKey, model, apiUrl, timeoutSeconds);
        }
        return new MockCodeJudge();
    }
}
