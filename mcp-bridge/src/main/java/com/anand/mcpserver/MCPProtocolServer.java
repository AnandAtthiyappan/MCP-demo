package com.anand.mcpserver;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.sun.net.httpserver.HttpServer;

import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class MCPProtocolServer {

    private static final ObjectMapper mapper = new ObjectMapper();

    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(
                new InetSocketAddress(8080), 0
        );

        server.createContext("/mcp", exchange -> {
            if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
                exchange.sendResponseHeaders(405, -1);
                return;
            }

            JsonNode request =
                    mapper.readTree(exchange.getRequestBody());

            ObjectNode response = handleRequest(request);

            byte[] bytes = response.toString()
                    .getBytes(StandardCharsets.UTF_8);

            exchange.getResponseHeaders()
                    .add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, bytes.length);

            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        });

        server.start();
        System.out.println("✅ Java MCP Server running at http://localhost:8080/mcp");
    }

    public static ObjectNode parseAndHandleRequest(String payload) {
        ObjectMapper mapper = new ObjectMapper();
        try {
            JsonNode node = mapper.readTree(payload);
            return handleRequest(node);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
    public static ObjectNode handleRequest(JsonNode req) {
        String method = req.get("method").asText();
        JsonNode id = req.get("id");

        ObjectNode res = mapper.createObjectNode();
        res.put("jsonrpc", "2.0");
        res.set("id", id);

        try {
            switch (method) {
                case "initialize" -> res.set("result", initialize());
                case "tools/list" -> res.set("result", listTools());
                case "tools/call" -> res.set("result", callTool(req));
                default -> res.set("error", error("Unknown method"));
            }
        } catch (Exception e) {
            res.set("error", error(e.getMessage()));
        }

        return res;
    }

    private static ObjectNode initialize() {
        ObjectNode result = mapper.createObjectNode();
        result.put("protocolVersion", "2024-11-05");

        result.putObject("serverInfo")
                .put("name", "java-google-mcp")
                .put("version", "1.0");

        return result;
    }

    private static ObjectNode listTools() {
        ObjectNode result = mapper.createObjectNode();

        var tools = result.putArray("tools");

        ObjectNode tool = tools.addObject();
        tool.put("name", GeminiConstants.TOOL_NAME);
        tool.put("description", GeminiConstants.TOOL_DESCRIPTION);

        ObjectNode schema = tool.putObject("inputSchema");
        schema.put("type", "object");
        ObjectNode props = schema.putObject("properties");
        ObjectNode promptProp = props.putObject("prompt");
        promptProp.put("type", "string");
        promptProp.put("description", "The prompt or question to ask the AI.");

        schema.putArray("required").add("prompt");
        JsonNode response = null;
        try {
            response = GeminiHttpService.listTools("");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return response != null ? (ObjectNode) response : result;
    }

    private static ObjectNode callTool(JsonNode req) {
        String toolName = req.get("params").get("name").asText();

        JsonNode args = req.get("params").get("arguments");

        if (!toolName.equals(GeminiConstants.TOOL_NAME)) {
            throw new RuntimeException("Unknown tool: " + toolName);
        }

        String query = args.has("prompt") ? args.get("prompt").asText() : args.get("query").asText();

        // REAL Google Search
        String geminiResult = null;
        try {
            geminiResult = GeminiHttpService.search(query);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        ObjectNode result = mapper.createObjectNode();
        var content = result.putArray("content");

        content.addObject()
                .put("type", "text")
                .put("text", geminiResult);
        return result;
    }

    private static ObjectNode error(String message) {
        ObjectNode err = mapper.createObjectNode();
        err.put("code", -32603);
        err.put("message", message);
        return err;
    }
}
