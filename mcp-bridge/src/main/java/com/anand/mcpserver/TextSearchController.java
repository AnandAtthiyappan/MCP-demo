package com.anand.mcpserver;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.Map;

@RestController
public class TextSearchController {

    private static final Logger log = LoggerFactory.getLogger(TextSearchController.class);
    private static final ObjectMapper mapper = new ObjectMapper();
    private GeminiSdkService geminiToolService = null;

    @Autowired
    public TextSearchController(GeminiSdkService geminiToolService) {
        this.geminiToolService = geminiToolService;
    }

    /**
     * This endpoint demonstrates handling a JSON payload as a raw String. This can be useful when you want to
     * process the JSON manually or pass it to another service without deserialization.
     */
    @PostMapping(value="/mcp/jsonAsString")
    public ResponseEntity<String> handleMcpStringRequest(@RequestBody String payload) {
         ObjectNode objNode = MCPProtocolServer.parseAndHandleRequest(payload);
        return ResponseEntity.ok(objNode.toString());
    }

    /**
     * This endpoint demonstrates handling a JSON payload as a Map, which can be useful for dynamic or loosely structured data.
     * It simply echoes back the received JSON as a Map.
     */
    @PostMapping(value="/mcp/jsonAsMap")
    public ResponseEntity<Map<String, Object>> handleMcpJsonNodeRequest(@RequestBody Map<String, Object> payload) {
        return ResponseEntity.ok(payload);
    }

    @PostMapping(value = "/mcp/message")
    public ResponseEntity<JsonNode> handleMcpMessage(@RequestBody JsonNode request) {
        String method = request.path("method").asText();
        
        if ("tools/list".equals(method)) {
            // Return tool metadata
            ObjectNode response = mapper.createObjectNode();
            response.put("jsonrpc", "2.0");
            response.set("id", request.get("id"));
            
            ObjectNode result = response.putObject("result");
            var tools = result.putArray("tools");
            
            ObjectNode tool = tools.addObject();
            tool.put("name", GeminiConstants.TOOL_NAME);
            tool.put("description", GeminiConstants.TOOL_DESCRIPTION);
            
            // Add inputSchema
            ObjectNode inputSchema = tool.putObject("inputSchema");
            inputSchema.put("type", "object");
            ObjectNode properties = inputSchema.putObject("properties");
            ObjectNode promptProp = properties.putObject("prompt");
            promptProp.put("type", "string");
            promptProp.put("description", "The prompt or question to ask the AI.");
            inputSchema.putArray("required").add("prompt");
            
            return ResponseEntity.ok(response);
        } else {
            ObjectNode errorResponse = mapper.createObjectNode();
            errorResponse.put("jsonrpc", "2.0");
            errorResponse.set("id", request.get("id"));
            errorResponse.put("error", "Unsupported method: " + method);
            return ResponseEntity.badRequest().body(errorResponse);
        }
}

    @PostMapping(value = "/mcp/geminiServiceRequest")
    public ResponseEntity<JsonNode> geminiServiceRequest(@RequestBody JsonNode request) {
        ObjectNode response = mapper.createObjectNode();
        response.put("jsonrpc", "2.0");
        response.set("id", (JsonNode) request.get("id"));
        String geminiResponse = "";
        String toolName = request.path("params").path("name").asText();
        if (GeminiConstants.TOOL_NAME.equalsIgnoreCase(toolName)) {
            // Support both 'prompt' and 'query' parameter names for compatibility
            JsonNode args = request.path("params").path("arguments");
            String prompt = args.has("prompt") ? args.path("prompt").asText() : args.path("query").asText();
            geminiResponse = geminiToolService.askGemini(prompt);
        }
        response.put("result", geminiResponse);
        return ResponseEntity.ok(response);
    }

}