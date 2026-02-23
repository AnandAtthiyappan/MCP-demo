package com.anand.mcp.client;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for MCP client.
 * These can be customized in application.yaml under the 'mcp' prefix.
 */
@ConfigurationProperties(prefix = "mcp.server")
public class McpClientProperties {

    /**
     * Base URL of the MCP server (default: http://localhost:8080/mcp)
     */
    private String baseUrl = "http://localhost:8080/mcp";

    /**
     * Name of the tool to invoke (default: askGemini)
     */
    private String toolName = "askGemini";

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getToolName() {
        return toolName;
    }

    public void setToolName(String toolName) {
        this.toolName = toolName;
    }
}
