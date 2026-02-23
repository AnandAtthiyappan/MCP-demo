# MCP Host - Streamlit UI

A Model Context Protocol (MCP) host application with a Streamlit web interface that allows users to enter prompts, convert them to JSON structure, and send them to an MCP server.

## Features

- **Interactive Web UI**: Clean Streamlit interface for entering prompts
- **JSON Conversion**: Automatically converts user prompts to MCP-compliant JSON structure
- **Server Communication**: Sends requests to the MCP server at configurable endpoints
- **Request History**: Tracks all requests and responses during the session
- **Configurable Options**: Customize server URL and MCP methods via sidebar

## Prerequisites

- Python 3.8+
- MCP Server running at `http://localhost:8080/mcp/geminiServiceRequest` (or your configured URL)

## Installation

1. Create and activate a virtual environment (recommended):

```bash
python -m venv venv
# Windows
.\venv\Scripts\activate
# Linux/Mac
source venv/bin/activate
```

2. Install dependencies:

```bash
pip install -r requirements.txt
```

## Running the Application

Start the Streamlit application:

```bash
streamlit run app.py
```

The application will open in your default browser at `http://localhost:8501`.

## Usage

1. **Configure Settings** (Sidebar):
   - Set the MCP Server URL (default: `http://localhost:8080/mcp/geminiServiceRequest`)
   - Select the MCP method to invoke

2. **Enter Prompt**:
   - Type your prompt in the text area
   - View the JSON preview automatically generated below

3. **Actions**:
   - Click "Convert to JSON" to see the JSON structure without sending
   - Click "Send to Server" to convert and send the request to the MCP server

4. **View Response**:
   - Server responses are displayed in the right column
   - All requests are saved in the history section

## Project Structure

```
pyhon-agent/
├── app.py              # Streamlit UI application
├── mcp_client.py       # MCP client for JSON conversion and API calls
├── requirements.txt    # Python dependencies
└── README.md           # This file
```

## MCP Request Format

The client generates JSON requests in the following format:

```json
{
  "jsonrpc": "2.0",
  "id": "unique-uuid",
  "method": "tools/list",
  "params": {
    "name": "gemini_search",
    "arguments": {
      "query": "Your prompt here",
      "timestamp": "2024-01-01T12:00:00.000000"
    },
    "context": {
      "source": "streamlit-ui",
      "version": "1.0.0"
    }
  }
}
```

## Supported MCP Methods

- `tools/list` - List available tools
- `tools/call` - Call a specific tool

## Troubleshooting

### Connection Error
If you see a connection error, ensure:
- The MCP server is running at the configured URL
- The server endpoint accepts POST requests with JSON content
- No firewall is blocking the connection

### Invalid JSON Response
The MCP server should return valid JSON responses. Check the server logs if you encounter parsing errors.
