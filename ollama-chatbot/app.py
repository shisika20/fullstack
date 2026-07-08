"""
Streamlit chat UI backed by a local Ollama model.

Run:
    streamlit run app.py
"""

import ollama
import streamlit as st

st.set_page_config(page_title="Ollama Chatbot", page_icon="💬", layout="centered")


def get_installed_models() -> list[str]:
    try:
        response = ollama.list()
        return [m["model"] for m in response.get("models", [])]
    except Exception:
        return []


def reset_chat():
    st.session_state.messages = []


with st.sidebar:
    st.header("Settings")

    available_models = get_installed_models()
    if available_models:
        model = st.selectbox("Model", available_models, index=0)
    else:
        st.warning("Could not reach Ollama. Is it running? (`ollama serve`)")
        model = st.text_input("Model name", value="llama3.2")

    system_prompt = st.text_area(
        "System prompt",
        value="You are a helpful, concise assistant.",
        height=100,
    )
    temperature = st.slider("Temperature", 0.0, 1.5, 0.7, 0.1)

    st.button("Clear chat", on_click=reset_chat, use_container_width=True)

st.title("💬 Ollama Chatbot")
st.caption(f"Chatting with `{model}` — running fully locally.")

if "messages" not in st.session_state:
    st.session_state.messages = []

for message in st.session_state.messages:
    with st.chat_message(message["role"]):
        st.markdown(message["content"])

if prompt := st.chat_input("Type a message..."):
    st.session_state.messages.append({"role": "user", "content": prompt})
    with st.chat_message("user"):
        st.markdown(prompt)

    chat_history = [{"role": "system", "content": system_prompt}] + st.session_state.messages

    with st.chat_message("assistant"):
        placeholder = st.empty()
        full_response = ""
        try:
            stream = ollama.chat(
                model=model,
                messages=chat_history,
                options={"temperature": temperature},
                stream=True,
            )
            for chunk in stream:
                full_response += chunk["message"]["content"]
                placeholder.markdown(full_response + "▌")
            placeholder.markdown(full_response)
        except Exception as e:
            full_response = f"⚠️ Error talking to Ollama: {e}"
            placeholder.markdown(full_response)

    st.session_state.messages.append({"role": "assistant", "content": full_response})
