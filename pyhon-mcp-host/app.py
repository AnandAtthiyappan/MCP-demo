"""
MCP Host - Streamlit UI Application

This application provides a web interface for interacting with an MCP server.
Users can enter prompts which are converted to JSON and sent to the MCP server.
"""
import streamlit as st
from mcp_client import MCPClient, format_json_display


# Page configuration
st.set_page_config(
    page_title="MCP Host",
    page_icon="🔗",
    layout="wide",
    initial_sidebar_state="expanded"
)

# Custom CSS for better styling
st.markdown("""
    <style>
    .main-header {
        font-size: 2.5rem;
        font-weight: bold;
        color: #1f77b4;
        margin-bottom: 1rem;
    }
    .sub-header {
        font-size: 1.2rem;
        color: #666;
        margin-bottom: 2rem;
    }
    .json-box {
        background-color: #f0f2f6;
        border-radius: 10px;
        padding: 1rem;
    }
    .success-box {
        background-color: #d4edda;
        border: 1px solid #c3e6cb;
        border-radius: 5px;
        padding: 0.5rem 1rem;
        color: #155724;
    }
    .error-box {
        background-color: #f8d7da;
        border: 1px solid #f5c6cb;
        border-radius: 5px;
        padding: 0.5rem 1rem;
        color: #721c24;
    }
    </style>
""", unsafe_allow_html=True)


def init_session_state():
    """Initialize session state variables."""
    if "history" not in st.session_state:
        st.session_state.history = []
    if "mcp_client" not in st.session_state:
        st.session_state.mcp_client = None


def main():
    """Main application entry point."""
    init_session_state()
    
    # Header
    st.markdown('<div class="main-header">MCP Host</div>', unsafe_allow_html=True)
    st.markdown(
        '<div class="sub-header">Model Context Protocol Interface - Enter prompts to interact with the MCP server</div>',
        unsafe_allow_html=True
    )
    
    # Sidebar configuration
    with st.sidebar:
        st.header("⚙️ Configuration")
        
        server_url = st.text_input(
            "MCP Server URL",
            value="http://localhost:8080/mcp/geminiServiceRequest",
            help="The URL of the MCP server endpoint"
        )
        
        method = st.selectbox(
            "MCP Method",
            options=[
                "tools/list",
                "tools/call"
            ],
            index=0,
            help="The MCP method to invoke"
        )
        
        st.divider()
        
        st.header("📊 Statistics")
        st.metric("Requests Made", len(st.session_state.history))
        
        if st.button("🗑️ Clear History", use_container_width=True):
            st.session_state.history = []
            st.rerun()
    
    # Initialize or update MCP client
    st.session_state.mcp_client = MCPClient(server_url=server_url)
    
    # Main content area
    col1, col2 = st.columns([1, 1])
    
    with col1:
        st.subheader("📝 Input Prompt")
        
        user_prompt = st.text_area(
            "Enter your prompt",
            height=200,
            placeholder="Type your prompt here...",
            help="Enter the text you want to send to the MCP server"
        )
        
        col_btn1, col_btn2 = st.columns(2)
        
        with col_btn1:
            convert_only = st.button(
                "🔄 Convert to JSON",
                use_container_width=True,
                help="Convert prompt to JSON without sending"
            )
        
        with col_btn2:
            send_request = st.button(
                "🚀 Send to Server",
                type="primary",
                use_container_width=True,
                help="Convert prompt to JSON and send to MCP server"
            )
        
        # JSON Preview
        if user_prompt:
            st.subheader("📋 JSON Preview")
            json_payload = st.session_state.mcp_client.prompt_to_json(user_prompt, method)
            st.code(format_json_display(json_payload), language="json")
    
    with col2:
        st.subheader("📤 Server Response")
        
        if convert_only and user_prompt:
            json_payload = st.session_state.mcp_client.prompt_to_json(user_prompt, method)
            st.info("JSON structure created (not sent to server)")
            st.code(format_json_display(json_payload), language="json")
        
        elif send_request and user_prompt:
            with st.spinner("Sending request to MCP server..."):
                result = st.session_state.mcp_client.process_prompt(user_prompt, method)
                
                # Add to history
                st.session_state.history.append({
                    "prompt": user_prompt,
                    "method": method,
                    "result": result
                })
                
                # Display response
                if result["response"].get("success"):
                    st.success("✅ Request successful!")
                    
                    st.write("**Status Code:**", result["response"].get("status_code"))
                    
                    st.write("**Response:**")
                    st.code(
                        format_json_display(result["response"].get("response", {})),
                        language="json"
                    )
                else:
                    st.error("❌ Request failed!")
                    st.write("**Error:**", result["response"].get("error"))
                    
                    if result["response"].get("details"):
                        with st.expander("Error Details"):
                            st.code(result["response"].get("details"))
                    
                    if result["response"].get("response_text"):
                        with st.expander("Server Response Text"):
                            st.code(result["response"].get("response_text"))
        
        elif send_request and not user_prompt:
            st.warning("⚠️ Please enter a prompt before sending.")
    
    # History section
    if st.session_state.history:
        st.divider()
        st.subheader("📜 Request History")
        
        for i, entry in enumerate(reversed(st.session_state.history)):
            idx = len(st.session_state.history) - i
            with st.expander(f"Request #{idx}: {entry['prompt'][:50]}..." if len(entry['prompt']) > 50 else f"Request #{idx}: {entry['prompt']}"):
                st.write("**Method:**", entry["method"])
                st.write("**Prompt:**", entry["prompt"])
                
                col_req, col_res = st.columns(2)
                with col_req:
                    st.write("**Request JSON:**")
                    st.code(format_json_display(entry["result"]["request"]), language="json")
                
                with col_res:
                    st.write("**Response:**")
                    st.code(format_json_display(entry["result"]["response"]), language="json")


if __name__ == "__main__":
    main()
