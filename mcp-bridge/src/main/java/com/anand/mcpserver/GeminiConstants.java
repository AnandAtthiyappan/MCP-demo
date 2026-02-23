package com.anand.mcpserver;

/**
 * Common constants shared between Gemini service implementations.
 */
public final class GeminiConstants {

    private GeminiConstants() {
        // Prevent instantiation
    }

    /**
     * Default system instruction for Gemini API calls.
     * Customize this to change how Gemini thinks and responds.
     */
    public static final String DEFAULT_SYSTEM_INSTRUCTION = 
            "You are a helpful AI assistant. Be concise and accurate in your responses. " +
            "When explaining technical concepts, use clear examples. " +
            "If you're unsure about something, say so.";

    /**
     * Environment variable keys
     */
    public static final String ENV_GEMINI_API_KEY = "GEMINI_API_KEY";
    public static final String ENV_GEMINI_MODEL = "GEMINI_MODEL";

    /**
     * MCP Tool configuration
     */
    public static final String TOOL_NAME = "askGemini";
    public static final String TOOL_DESCRIPTION = "Invoke Google Gemini to generate creative content or explain complex topics";
}
