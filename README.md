# DocuMind

An AI-powered PDF question-answering application built with **Spring
Boot, Spring AI, React, Ollama, Qdrant, and PostgreSQL**.

DocuMind lets users upload PDF documents and ask questions about their
content using Retrieval-Augmented Generation (RAG). Instead of relying
only on the language model's general knowledge, the application
retrieves relevant document chunks from a vector database and uses them
to generate context-aware answers.

## Features

-   **PDF upload:** Upload PDF documents for processing.
-   **Document processing:** Extract text from PDFs and split it into
    smaller chunks.
-   **Vector search:** Generate embeddings and store document chunks in
    Qdrant.
-   **RAG-based question answering:** Retrieve relevant document content
    and provide it as context to the AI model.
-   **Conversation management:** Create, view, switch between, and
    delete chat sessions.
-   **Persistent chat history:** Store conversation/session data in
    PostgreSQL.
-   **Local AI models:** Use Ollama to run the chat and embedding models
    locally.
-   **Source context:** Return retrieved document content and metadata
    with AI answers.

## Technology Stack

### Backend

-   Java
-   Spring Boot
-   Spring AI
-   Spring Web
-   Ollama
-   Qdrant
-   PostgreSQL
-   Maven

### Frontend

-   React
-   Vite
-   JavaScript
-   Axios
-   CSS
-   React Icons

### AI Models

-   **Chat model:** `qwen3:4b`
-   **Embedding model:** `nomic-embed-text`

## Architecture

``` text
                 +-----------------------+
                 |      React UI         |
                 |  Chat and PDF Upload  |
                 +-----------+-----------+
                             |
                             | HTTP / REST
                             v
                 +-----------------------+
                 |   Spring Boot API     |
                 +-----------+-----------+
                             |
              +--------------+--------------+
              |                             |
              v                             v
     +------------------+          +------------------+
     |  Chat Service    |          | Document Service |
     +--------+---------+          +--------+---------+
              |                             |
              v                             v
     +------------------+          +------------------+
     | Spring AI        |          | PDF Extraction   |
     | ChatClient       |          | and Text Splitting|
     +--------+---------+          +--------+---------+
              |                             |
              v                             v
     +------------------+          +------------------+
     | Ollama           |          | Embedding Model  |
     | qwen3:4b         |          | nomic-embed-text |
     +------------------+          +--------+---------+
                                             |
                                             v
                                    +------------------+
                                    | Qdrant           |
                                    | Vector Database  |
                                    +------------------+

                 +-----------------------+
                 | PostgreSQL            |
                 | Sessions and          |
                 | Conversation History  |
                 +-----------------------+
```

## How It Works

### 1. PDF ingestion

1.  The user uploads a PDF through the React application.
2.  The Spring Boot backend receives the file.
3.  Spring AI's PDF document reader extracts the text.
4.  The extracted content is split into smaller chunks.
5.  The embedding model converts the chunks into vector embeddings.
6.  The chunks, embeddings, and associated metadata are stored in
    Qdrant.

### 2. Question answering with RAG

1.  The user submits a question in a conversation.
2.  The backend creates a prompt using Spring AI.
3.  Relevant document chunks are retrieved from Qdrant through the RAG
    retrieval flow.
4.  The retrieved content is supplied as context to the chat model.
5.  Ollama generates an answer based on the question and retrieved
    context.
6.  The answer is returned to the React application.

### 3. Conversation management

Conversation sessions and chat history are managed through the backend
and persisted using PostgreSQL. Users can create conversations, reopen
existing ones, and delete conversations.

## Prerequisites

Install the following before running the application:

-   Java version compatible with the project's Spring Boot configuration
-   Maven
-   Node.js and npm
-   PostgreSQL
-   Qdrant
-   Ollama

Pull the models used by the application:

``` bash
ollama pull qwen3:4b
ollama pull nomic-embed-text
```

Make sure Ollama is running and that PostgreSQL and Qdrant are
available.

## Getting Started

### 1. Clone the repository

``` bash
git clone https://github.com/YOUR_USERNAME/DocuMind.git
cd DocuMind
```

Replace `YOUR_USERNAME` with your GitHub username.

### 2. Configure the backend

Open the backend project and configure the required database, Qdrant,
and Ollama connection settings in your Spring Boot configuration.

Example configuration outline (adjust property names and values to match
your project):

``` yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/documind
    username: YOUR_DB_USERNAME
    password: YOUR_DB_PASSWORD

  ai:
    ollama:
      base-url: http://localhost:11434
      chat:
        options:
          model: qwen3:4b
      embedding:
        options:
          model: nomic-embed-text
```

Configure the Qdrant connection using the properties required by your
Spring AI Qdrant integration.

**Do not commit real passwords, API keys, or other secrets.** Use
environment variables or a local, untracked configuration file for
sensitive values.

Run the Spring Boot application:

``` bash
./mvnw spring-boot:run
```

On Windows:

``` powershell
mvnw.cmd spring-boot:run
```

If the project does not include the Maven Wrapper, use:

``` bash
mvn spring-boot:run
```

### 3. Run the frontend

Open a terminal in the frontend directory:

``` bash
npm install
npm run dev
```

Open the local URL printed by Vite in your terminal.

## Project Structure

The following is a suggested overview. Your actual folder names may
differ.

``` text
DocuMind/
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   └── resources/
│   │   └── test/
│   └── pom.xml
├── frontend/
│   ├── src/
│   │   ├── components/
│   │   ├── services/
│   │   └── App.jsx
│   ├── package.json
│   └── index.html
├── .gitignore
└── README.md
```

## API Overview

The application includes endpoints for operations such as:

  -----------------------------------------------------------------------------------
  Operation               Endpoint                            Purpose
  ----------------------- ----------------------------------- -----------------------
  Create session          `POST /api/sessions`                Create a conversation

  List sessions           `GET /api/sessions`                 Retrieve conversations

  Get messages            `GET /api/sessions/{id}/messages`   Retrieve conversation
                                                              messages

  Delete session          `DELETE /api/sessions/{id}`         Delete a conversation

  Ask a question          `POST /api/chat/ask`                Submit a question and
                                                              receive an answer

  Stream an answer        `POST /api/chat/stream`             Streaming endpoint
                                                              under development

  Upload PDF              `POST /api/documents/upload`        Upload a PDF document
  -----------------------------------------------------------------------------------

Check the backend controllers for the exact request and response
formats.

## Current Status

This project is being developed as a learning project to explore Spring
AI and build a complete document question-answering application.

Implemented areas include the React interface, PDF upload flow,
RAG-based chat integration, and conversation management. Streaming
response handling and further reliability improvements are still being
refined.

## Future Improvements

-   Improve and complete end-to-end streaming response handling.
-   Persist and restore source references with conversation history.
-   Add automated backend and frontend tests.
-   Improve document-level access control and session isolation.
-   Add Docker Compose support for the application and its dependencies.
-   Improve error handling, validation, and deployment configuration.
-   Add authentication and user-specific document management.

## Learning Goals

This project explores practical implementation of:

-   Spring AI `ChatClient`
-   Local LLM integration with Ollama
-   Embeddings and vector databases
-   PDF document loading and text splitting
-   Retrieval-Augmented Generation (RAG)
-   Conversation memory and session persistence
-   React integration with Spring Boot APIs

## License

No license has been specified yet. Add a license if you want others to
reuse, modify, or distribute this project.
