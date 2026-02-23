package com.anand.mcpserver;

import com.google.genai.Client;
import com.google.genai.types.Content;
import com.google.genai.types.GenerateContentConfig;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.Part;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springaicommunity.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Service;

/**
 * Class uses the Google gen-ai dependency to invoke the Gemini API. The GEMINI_API_KEY environment variable
 * must be set with a valid API key for authentication.

 */
@Service
public class GeminiSdkService {

    private final Client client;
    private static final String MODEL = System.getenv(GeminiConstants.ENV_GEMINI_MODEL);
    public GeminiSdkService() {
        // Initialize the Google GenAI Client
        this.client = new Client();
        // Note: The SDK typically picks up GEMINI_API_KEY from env
    }

    @McpTool(description = "Invoke Google Gemini to generate creative content or explain complex topics.")
    public String askGemini(
            @McpToolParam(description = "The prompt or question to ask the AI.") String prompt) {
        return askGemini(prompt, GeminiConstants.DEFAULT_SYSTEM_INSTRUCTION);
    }

    /**
     * Invoke Gemini with a custom system instruction
     */
    public String askGemini(String prompt, String systemInstruction) {
        try {
            GenerateContentConfig config = GenerateContentConfig.builder()
                    .systemInstruction(Content.fromParts(
                            Part.fromText(systemInstruction)
                    ))
                    .build();

            GenerateContentResponse response = client.models.generateContent(
                    MODEL,
                    prompt,
                    config
            );
            return response.text();
        } catch (Exception e) {
            return "Error calling Google GEMINI API: " + e.getMessage();
        }
    }
}