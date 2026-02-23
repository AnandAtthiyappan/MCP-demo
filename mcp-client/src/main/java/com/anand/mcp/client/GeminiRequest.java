package com.anand.mcp.client;

/**
 * This class represents a request object from mcp-client to mcp-server. Its not used as of now.
 * Plan to use it in future to create a more structured request object instead of sending raw
 * json string from client to server.
 */
public class GeminiRequest {
    private String prompt;

    public GeminiRequest(String prompt) {
        this.prompt = prompt;
    }

    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }
}

