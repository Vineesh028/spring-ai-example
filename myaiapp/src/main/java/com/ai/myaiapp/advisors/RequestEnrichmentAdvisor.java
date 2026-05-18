package com.ai.myaiapp.advisors;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.prompt.Prompt;

@Slf4j
public class RequestEnrichmentAdvisor implements CallAdvisor {


    @Override
    public ChatClientResponse adviseCall(
            ChatClientRequest chatClientRequest,
            CallAdvisorChain callAdvisorChain) {

        // Extract metadata from advisor context
        String vin = get(chatClientRequest, "vin", "UNKNOWN");
        String model = get(chatClientRequest, "model", "UNKNOWN");
        String region = get(chatClientRequest, "region", "GLOBAL");
        String softwareVersion = get(chatClientRequest, "softwareVersion", "N/A");
        String ecu = get(chatClientRequest, "ecu", "GENERIC");

        // Original prompt
        String originalPrompt = chatClientRequest.prompt().getContents();

        // Enriched prompt
        String enrichedPrompt = """
            Vehicle Context:
            - VIN: %s
            - Model: %s
            - Region: %s
            - Software Version: %s
            - ECU: %s

            Instructions:
            - Prioritize vehicle safety
            - Recommend OTA-safe actions only
            - Avoid unsupported firmware operations

            User Request:
            %s
            """
                .formatted(
                        vin,
                        model,
                        region,
                        softwareVersion,
                        ecu,
                        originalPrompt
                );

        log.debug("Enriched AI request for VIN={}", vin);

        // Create enriched prompt
        Prompt enrichedPromptObject = new Prompt(enrichedPrompt);

        // Build modified request
        ChatClientRequest enrichedRequest = chatClientRequest.mutate()
                .prompt(enrichedPromptObject)
                .build();

        // Continue advisor chain
        return callAdvisorChain.nextCall(enrichedRequest);
    }

    @Override
    public String getName() {
        return "request-enrichment-advisor";
    }

    @Override
    public int getOrder() {
        return 0;
    }

    private String get(
            ChatClientRequest request,
            String key,
            String defaultValue) {

        Object value = request.context().get(key);

        return value != null
                ? value.toString()
                : defaultValue;
    }
}