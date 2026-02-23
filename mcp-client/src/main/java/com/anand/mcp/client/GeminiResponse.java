package com.anand.mcp.client;

/**
 * This class represents a response object from mcp-server to mcp-client. Its not used as of now.
 * Plan to use it in future to create a more structured response object instead of sending raw
 * json string from client to server.
 */
public class GeminiResponse {
    private String output;

    public GeminiResponse(String output) {
        this.output = output;
    }
    public String getOutput() {
        return output;
    }

    public void setOutput(String output) {
        this.output = output;
    }
}