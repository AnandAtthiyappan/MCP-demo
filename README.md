# MCP Demo Project

A demonstration of the **Model Context Protocol (MCP)** architecture using Spring Boot and Python. This project showcases how AI agents can discover and invoke tools through a standardized protocol.

## Architecture Overview

```
┌─────────────────┐     ┌─────────────────┐     ┌─────────────────┐
│    MCP Host     │────►│   MCP Client    │────►│   MCP Server    │
│  (mcp-host)     │     │  (mcp-client)   │     │  (mcp-bridge)   │
│   Port: 8081    │     │   (Library)     │     │   Port: 8080    │
└─────────────────┘     └─────────────────┘     └─────────────────┘
                                                        │
┌─────────────────┐                                     │
│ Python MCP Host │─────────────────────────────────────┘
│(pyhon-mcp-host) │
│   Port: 8501    │
└─────────────────┘
```

## Modules

### 1. mcp-bridge (MCP Server)
**Location:** `mcp-bridge/`  
**Port:** 8080  
**Technology:** Spring Boot

The MCP Server exposes tools that can be discovered and invoked by MCP clients. It handles:

- **Tool Registration** - Methods annotated with `@McpTool` are automatically registered
- **Tool Discovery** - Responds to `tools/list` requests with available tools and their schemas
- **Tool Execution** - Processes `tools/call` requests and invokes the appropriate service methods

**Key Components:**
- `GeminiToolService` - Exposes `askGemini` tool using `@McpTool` annotation
- `TextSearchController` - REST controller handling MCP JSON-RPC requests
- `GeminiSearchAPI` - Utility class for direct Gemini API calls

**Endpoints:**
| Endpoint | Description |
|----------|-------------|
| `POST /mcp/message` | Main MCP endpoint for `tools/list` and `tools/call` |
| `POST /mcp/geminiServiceRequest` | Direct Gemini tool invocation |

---

### 2. mcp-client (MCP Client Library)
**Location:** `mcp-client/`  
**Technology:** Spring Boot (WebFlux)

A reusable client library that communicates with the MCP Server using the JSON-RPC protocol over HTTP.

**Key Features:**
- `discoverTools()` - Calls `tools/list` to get available tools
- `generateRequest()` - Invokes tools via `tools/call`
- Reactive programming with `Mono<JsonNode>` responses

**Usage:**
```java
@Autowired
private McpClient mcpClient;

// Discover available tools
Mono<JsonNode> tools = mcpClient.discoverTools();

// Invoke a tool
Mono<JsonNode> result = mcpClient.generateRequest("Explain quantum computing");
```

---

### 3. mcp-host (Spring Boot MCP Host)
**Location:** `mcp-host/`  
**Port:** 8081  
**Technology:** Spring Boot

A Spring Boot application that acts as an MCP host, providing REST endpoints for end users to interact with the MCP ecosystem.

**Key Components:**
- `ChatController` - Exposes user-friendly endpoints that delegate to `McpClient`

**Endpoints:**
| Endpoint | Description |
|----------|-------------|
| `POST /mcpHost/stringChat` | Send a text prompt to Gemini |
| `GET /mcpHost/chat` | Send a JSON prompt to Gemini |

---

### 4. pyhon-mcp-host (Python MCP Host)
**Location:** `pyhon-mcp-host/`  
**Port:** 8501  
**Technology:** Python, Streamlit

A Python-based MCP host with an interactive web UI built using Streamlit.

**Key Features:**
- **Interactive Web UI** - Clean interface for entering prompts
- **JSON Conversion** - Automatically converts prompts to MCP-compliant JSON
- **Request History** - Tracks all requests and responses during the session
- **Configurable Settings** - Customize server URL and MCP methods

**Running:**
```bash
cd pyhon-mcp-host
pip install -r requirements.txt
streamlit run app.py
```

---

## MCP Protocol Overview

The Model Context Protocol uses JSON-RPC 2.0 for communication:

### Tool Discovery (`tools/list`)
```json
// Request
{"jsonrpc": "2.0", "id": "1", "method": "tools/list", "params": {}}

// Response
{
  "jsonrpc": "2.0",
  "id": "1",
  "result": {
    "tools": [{
      "name": "askGemini",
      "description": "Invoke Google Gemini to generate creative content",
      "inputSchema": {
        "type": "object",
        "properties": {
          "prompt": {"type": "string", "description": "The prompt or question to ask the AI"}
        },
        "required": ["prompt"]
      }
    }]
  }
}
```

### Tool Invocation (`tools/call`)
```json
// Request
{
  "jsonrpc": "2.0",
  "id": "1",
  "method": "tools/call",
  "params": {
    "name": "askGemini",
    "arguments": {"prompt": "Explain quantum computing"}
  }
}

// Response
{"jsonrpc": "2.0", "id": "1", "result": "Quantum computing is..."}
```

---

## Prerequisites

- **Java 17+** - For Spring Boot modules
- **Maven** - Build tool for Java projects
- **Python 3.8+** - For Python MCP Host
- **Google Gemini API Key** - Set as environment variable `GEMINI_API_KEY`
- **Gemini Model** - Set as environment variable `GEMINI_MODEL` (e.g., `gemini-2.5-flash`)

## Quick Start

1. **Set environment variables:**
   ```bash
   export GEMINI_API_KEY=your_api_key
   export GEMINI_MODEL=gemini-2.5-flash
   ```

2. **Start MCP Server (mcp-bridge):**
   ```bash
   cd mcp-bridge
   ./mvnw spring-boot:run
   ```

3. **Start MCP Host (mcp-host):**
   ```bash
   cd mcp-host
   ./mvnw spring-boot:run
   ```

4. **Or use Python MCP Host:**
   ```bash
   cd pyhon-mcp-host
   streamlit run app.py
   ```

## License

This project is for demonstration purposes.
