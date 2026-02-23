package com.anand.mcp.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Service
public class McpClient {

    private final WebClient webClient;
    private final McpClientProperties properties;
    private static final ObjectMapper mapper = new ObjectMapper();

    public McpClient(WebClient.Builder builder, McpClientProperties properties) {
        this.properties = properties;
        this.webClient = builder
                .baseUrl(properties.getBaseUrl())
                .build();
    }

    public Mono<JsonNode> discoverTools() {
        ObjectNode request = mapper.createObjectNode();
        request.put("jsonrpc", "2.0");
        request.put("id", UUID.randomUUID().toString());
        request.put("method", "tools/list");
        request.putObject("params");

        return webClient.post()
                .uri("/message")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(JsonNode.class);
    }

    public Mono<JsonNode> generateRequest(String prompt) {
        ObjectNode request = mapper.createObjectNode();
        request.put("jsonrpc", "2.0");
        request.put("id", UUID.randomUUID().toString());
        request.put("method", "tools/call");
        request.putObject("params")
                .put("name", properties.getToolName())
                .putObject("arguments")
                .put("prompt", prompt);

        return webClient.post()
                .uri("/geminiServiceRequest")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(JsonNode.class);
    }
}
