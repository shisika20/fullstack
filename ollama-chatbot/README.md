# Ollama Chatbot (Streamlit UI)

A minimal, local chatbot with a web UI, powered by [Ollama](https://ollama.com).
Everything runs on your machine — no API keys, no data leaves your computer.

## 1. Install Ollama

Download and install from https://ollama.com/download (Windows/macOS/Linux).

Verify it's running:

```bash
ollama --version
```

## 2. Pull a model

```bash
ollama pull llama3.2
```

Any other model works too, e.g. `ollama pull mistral` or `ollama pull qwen2.5`.
List installed models with `ollama list`.

## 3. Install Python dependencies

```bash
cd ollama-chatbot
python -m venv venv
source venv/bin/activate   # Windows: venv\Scripts\activate
pip install -r requirements.txt
```

## 4. Run the chatbot

```bash
streamlit run app.py
```

This opens a browser tab at `http://localhost:8501` with a chat UI. Pick the
model, set a system prompt / temperature in the sidebar, and start chatting.
The app talks to Ollama's local server (`http://localhost:11434` by default),
so make sure `ollama serve` is running (it's started automatically after
install on most systems).

## Do you need to train the model on your own data?

**No, not for general chatting.** Models pulled via `ollama pull` are already
pretrained (e.g. Llama 3.2, Mistral). They work out of the box for
conversation, Q&A, coding help, etc.

You'd only need to customize further if you want the bot to know about
**your own private/domain-specific data** it wasn't trained on. There are two
common approaches, from easiest to hardest:

1. **RAG (Retrieval-Augmented Generation)** — recommended for most cases.
   Keep the base model as-is, but retrieve relevant chunks from your own
   documents (PDFs, docs, DB) and inject them into the prompt as context
   before asking the model. No training required. Libraries like
   `langchain`, `llama-index`, or a simple vector store (Chroma, FAISS) +
   embeddings from Ollama (`ollama pull nomic-embed-text`) work well.
2. **Custom system prompt / Modelfile** — for lightweight behavior/persona
   tweaks (tone, instructions, default context), you can create an Ollama
   `Modelfile` that wraps a base model with a fixed system prompt, without
   any training.
3. **Fine-tuning** — only needed if you want to change the model's
   underlying behavior/style/knowledge in a deep way (e.g. specialized
   terminology, consistent output format). This requires more setup (tools
   like `unsloth`, `axolotl`, or LoRA fine-tuning), a training dataset, and a
   GPU. Ollama itself doesn't fine-tune models; you'd fine-tune elsewhere
   and then import the resulting weights via a `Modelfile`.

For most "chatbot with my own knowledge base" use cases, start with RAG —
it's fast to set up and doesn't require any training pipeline.
