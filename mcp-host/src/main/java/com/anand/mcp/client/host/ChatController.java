package com.anand.mcp.client.host;

import com.anand.mcp.client.McpClient;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/mcpHost")
public class ChatController {

    private final McpClient mcpClient;

    public ChatController(McpClient mcpClient) {
        this.mcpClient = mcpClient;
    }

    @PostMapping("/stringChat")
    public Mono<JsonNode> chat(@RequestBody String prompt) {
        return mcpClient.generateRequest(prompt);
    }

    @GetMapping("/chat")
    public Mono<JsonNode> chatGemini(@RequestBody JsonNode request) {
        String prompt = null;
        if (request.has("prompt"))
            prompt = request.get("prompt").asText();
        return mcpClient.generateRequest(prompt);
    }
}
