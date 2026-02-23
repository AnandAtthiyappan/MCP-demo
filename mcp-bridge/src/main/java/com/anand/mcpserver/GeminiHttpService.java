package com.anand.mcpserver;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;


public class GeminiHttpService {

    private static final String API_KEY = System.getenv(GeminiConstants.ENV_GEMINI_API_KEY);

    private static final String MODEL = System.getenv(GeminiConstants.ENV_GEMINI_MODEL);

    private static final HttpClient client = HttpClient.newHttpClient();

    private static final ObjectMapper mapper = new ObjectMapper();

    /**
     * Search with default system instruction
     */
    public static String search(String prompt) throws Exception {
        return search(prompt, GeminiConstants.DEFAULT_SYSTEM_INSTRUCTION);
    }

    /**
     * Search with custom system instruction
     */
    public static String search(String prompt, String systemInstruction)
            throws Exception {

        String endpoint =
                "https://generativelanguage.googleapis.com/v1beta/models/"
                        + MODEL
                        + ":generateContent?key="
                        + API_KEY;

        ObjectNode body = mapper.createObjectNode();

        // Add system instruction if provided
        if (systemInstruction != null && !systemInstruction.isEmpty()) {
            ObjectNode sysInstr = body.putObject("system_instruction");
            sysInstr.putArray("parts")
                    .addObject()
                    .put("text", systemInstruction);
        }

        // User content
        ObjectNode content = body.putArray("contents").addObject();
        content.put("role", "user");
        content.putArray("parts")
                .addObject()
                .put("text", prompt);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(endpoint))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();

        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException(response.body());
        }

        JsonNode json = mapper.readTree(response.body());

        return json
                .path("candidates")
                .get(0)
                .path("content")
                .path("parts")
                .get(0)
                .path("text")
                .asText();
    }

    public static JsonNode listTools(String prompt)
            throws Exception {

        String endpoint =
                "https://generativelanguage.googleapis.com/v1beta/models?key=" + API_KEY;

        ObjectNode body = mapper.createObjectNode();
        ObjectNode content = body
                .putArray("contents")
                .addObject();

        content.putArray("parts")
                .addObject()
                .put("text", prompt);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(endpoint))
                .header("Content-Type", "application/json")
                .GET()
                .build();

        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException(response.body());
        }


        JsonNode json = mapper.readTree(response.body());
        return json;

    }
}
