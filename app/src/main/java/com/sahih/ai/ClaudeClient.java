package com.sahih.ai;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.anthropic.models.beta.AnthropicBeta;
import com.anthropic.models.beta.messages.BetaContentBlock;
import com.anthropic.models.beta.messages.BetaMessage;
import com.anthropic.models.beta.messages.BetaOutputConfig;
import com.anthropic.models.beta.messages.BetaStopReason;
import com.anthropic.models.beta.messages.MessageCreateParams;

/**
 * Thin wrapper around the official Anthropic Java SDK for the "Explain more" feature (FR04.11).
 * Written in Java so the Kotlin 1.9 compiler never has to read the SDK's Kotlin metadata.
 *
 * TODO(D4/production): do not ship an API key inside the APK. Route the call through a small
 *  backend that holds the key (SR11). For the FYP demo the key is read from local.properties.
 */
public final class ClaudeClient {
    private final AnthropicClient client;
    private final String model;

    public ClaudeClient(String apiKey, String model) {
        this.client = AnthropicOkHttpClient.builder().apiKey(apiKey).build();
        this.model = model;
    }

    /** Returns the explanation text. Throws on network or API errors. */
    public String explain(String system, String user) {
        MessageCreateParams params = MessageCreateParams.builder()
                .model(model)
                .maxTokens(1024L)
                .system(system)
                .addUserMessage(user)
                // A short explanation is a simple task, so low effort keeps it fast (NFR06: 10 s).
                .outputConfig(BetaOutputConfig.builder().effort(BetaOutputConfig.Effort.LOW).build())
                // If the request is declined by a safety classifier, let the API retry on a fallback model.
                .fallbacksDefault()
                .addBeta(AnthropicBeta.SERVER_SIDE_FALLBACK_2026_07_01)
                .build();
        BetaMessage message = client.beta().messages().create(params);
        if (message.stopReason().isPresent() && message.stopReason().get().equals(BetaStopReason.REFUSAL)) {
            throw new IllegalStateException("The AI service declined to explain this message.");
        }
        StringBuilder out = new StringBuilder();
        for (BetaContentBlock block : message.content()) {
            block.text().ifPresent(t -> out.append(t.text()));
        }
        return out.toString().trim();
    }
}
