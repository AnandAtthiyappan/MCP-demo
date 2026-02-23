"""
MCP Client module for handling JSON conversion and API communication.
"""
import json
import uuid
from datetime import datetime
from typing import Any, Dict, Optional
import requests
from pydantic import BaseModel


class MCPRequest(BaseModel):
    """MCP Request structure."""
    jsonrpc: str = "2.0"
    id: str
    method: str
    params: Dict[str, Any]


class MCPResponse(BaseModel):
    """MCP Response structure."""
    jsonrpc: str = "2.0"
    id: str
    result: Optional[Dict[str, Any]] = None
    error: Optional[Dict[str, Any]] = None


class MCPClient:
    """
    MCP Client that converts user prompts to JSON structure
    and communicates with an MCP server.
    """
    
    def __init__(self, server_url: str = "http://localhost:8080/mcp/geminiServiceRequest"):
        """
        Initialize the MCP Client.
        
        Args:
            server_url: The URL of the MCP server endpoint
        """
        self.server_url = server_url
        self.headers = {
            "Content-Type": "application/json",
            "Accept": "application/json"
        }
    
    def create_request_id(self) -> str:
        """Generate a unique request ID."""
        return str(uuid.uuid4())
    
    def prompt_to_json(self, prompt: str, method: str = "tools/list") -> Dict[str, Any]:
        """
        Convert a user prompt string to MCP-compliant JSON structure.
        
        Args:
            prompt: The user's input prompt
            method: The MCP method to invoke (default: tools/list)
            
        Returns:
            A dictionary representing the MCP JSON request
        """
        request = MCPRequest(
            id=self.create_request_id(),
            method=method,
            params={
                "name": "askGemini",
                "arguments": {
                    "prompt": prompt,
                    "timestamp": datetime.utcnow().isoformat()
                },
                "context": {
                    "source": "streamlit-ui",
                    "version": "1.0.0"
                }
            }
        )
        return request.model_dump()
    
    def send_request(self, json_payload: Dict[str, Any]) -> Dict[str, Any]:
        """
        Send the JSON payload to the MCP server.
        
        Args:
            json_payload: The MCP-formatted JSON request
            
        Returns:
            The server's response as a dictionary
        """
        try:
            response = requests.post(
                self.server_url,
                json=json_payload,
                headers=self.headers,
                timeout=30
            )
            response.raise_for_status()
            return {
                "success": True,
                "status_code": response.status_code,
                "response": response.json() if response.text else {}
            }
        except requests.exceptions.ConnectionError as e:
            return {
                "success": False,
                "error": f"Connection error: Unable to connect to {self.server_url}. Make sure the MCP server is running.",
                "details": str(e)
            }
        except requests.exceptions.Timeout as e:
            return {
                "success": False,
                "error": "Request timeout: The server took too long to respond.",
                "details": str(e)
            }
        except requests.exceptions.HTTPError as e:
            return {
                "success": False,
                "error": f"HTTP error: {e.response.status_code}",
                "details": str(e),
                "response_text": e.response.text if e.response else None
            }
        except requests.exceptions.RequestException as e:
            return {
                "success": False,
                "error": f"Request error: {str(e)}",
                "details": str(e)
            }
        except json.JSONDecodeError as e:
            return {
                "success": False,
                "error": "Invalid JSON response from server",
                "details": str(e)
            }
    
    def process_prompt(self, prompt: str, method: str = "tools/list") -> Dict[str, Any]:
        """
        Full pipeline: Convert prompt to JSON and send to MCP server.
        
        Args:
            prompt: The user's input prompt
            method: The MCP method to invoke
            
        Returns:
            A dictionary containing the JSON payload sent and server response
        """
        json_payload = self.prompt_to_json(prompt, method)
        response = self.send_request(json_payload)
        
        return {
            "request": json_payload,
            "response": response
        }


def format_json_display(data: Dict[str, Any]) -> str:
    """
    Format JSON data for display with proper indentation.
    
    Args:
        data: Dictionary to format
        
    Returns:
        Formatted JSON string
    """
    return json.dumps(data, indent=2, default=str)
