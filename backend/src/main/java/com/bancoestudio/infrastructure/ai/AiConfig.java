package com.bancoestudio.infrastructure.ai;

import com.bancoestudio.domain.port.out.GeneradorQuizPort;
import com.bancoestudio.infrastructure.config.AiProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.googleai.GoogleAiGeminiChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.Locale;

/**
 * Selecciona el adaptador del Agente de IA según AI_PROVIDER (openai | gemini | demo).
 */
@Configuration
public class AiConfig {

    private static final Logger log = LoggerFactory.getLogger(AiConfig.class);

    @Bean
    public GeneradorQuizPort generadorQuizPort(AiProperties propiedades, ObjectMapper objectMapper) {
        String proveedor = propiedades.provider() == null ? "demo" : propiedades.provider().trim().toLowerCase(Locale.ROOT);
        return switch (proveedor) {
            case "openai" -> {
                AiProperties.Proveedor openai = requerirApiKey(propiedades.openai(), "OPENAI_API_KEY");
                ChatModel modelo = OpenAiChatModel.builder()
                        .apiKey(openai.apiKey())
                        .modelName(openai.model())
                        .temperature(propiedades.temperature())
                        .timeout(Duration.ofSeconds(propiedades.timeoutSeconds()))
                        .maxRetries(2)
                        .strictJsonSchema(true)
                        .build();
                log.info("Agente de IA: OpenAI ({})", openai.model());
                yield new LangChain4jQuizGeneratorAdapter(modelo, objectMapper, "openai:" + openai.model());
            }
            case "gemini" -> {
                AiProperties.Proveedor gemini = requerirApiKey(propiedades.gemini(), "GEMINI_API_KEY");
                ChatModel modelo = GoogleAiGeminiChatModel.builder()
                        .apiKey(gemini.apiKey())
                        .modelName(gemini.model())
                        .temperature(propiedades.temperature())
                        .timeout(Duration.ofSeconds(propiedades.timeoutSeconds()))
                        .maxRetries(2)
                        .build();
                log.info("Agente de IA: Google Gemini ({})", gemini.model());
                yield new LangChain4jQuizGeneratorAdapter(modelo, objectMapper, "gemini:" + gemini.model());
            }
            case "demo" -> {
                log.warn("Agente de IA en modo DEMO: las preguntas se generan localmente sin un modelo de lenguaje");
                yield new DemoQuizGeneratorAdapter();
            }
            default -> throw new IllegalStateException("AI_PROVIDER inválido: '" + propiedades.provider()
                    + "'. Valores permitidos: openai, gemini, demo");
        };
    }

    private static AiProperties.Proveedor requerirApiKey(AiProperties.Proveedor proveedor, String variable) {
        if (proveedor == null || proveedor.apiKey() == null || proveedor.apiKey().isBlank()) {
            throw new IllegalStateException("Falta la variable de entorno " + variable
                    + " (o usa AI_PROVIDER=demo para desarrollo)");
        }
        return proveedor;
    }
}
