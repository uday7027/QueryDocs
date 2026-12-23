import { useEffect, useState } from "react";

import Sidebar from "./components/Sidebar";
import ChatWindow from "./components/ChatWindow";

import {
  createSession,
  getSessions,
  getMessages,
  deleteSession,
  streamAnswer,
  uploadDocument,
} from "./services/api";

import "./App.css";

function App() {
  const [conversations, setConversations] = useState([]);
  const [activeSessionId, setActiveSessionId] = useState(null);
  const [messages, setMessages] = useState([]);

  const [loading, setLoading] = useState(false);
  const [uploading, setUploading] = useState(false);
  const [error, setError] = useState("");

  // Load all conversations when the application starts
  useEffect(() => {
    loadConversations();
  }, []);

  // Fetch conversations
  const loadConversations = async () => {
    try {
      const response = await getSessions();
      setConversations(response.data);
    } catch (error) {
      console.error("Load conversations error:", error);
      setError("Unable to load conversations.");
    }
  };

  // Create a new conversation
  const handleNewChat = async () => {
    try {
      setLoading(true);
      setError("");

      const response = await createSession();
      const newConversation = response.data;

      setConversations((previous) => [newConversation, ...previous]);

      setActiveSessionId(newConversation.id);
      setMessages([]);
    } catch (error) {
      console.error("Create session error:", error);
      setError("Unable to create a conversation.");
    } finally {
      setLoading(false);
    }
  };

  // Select an existing conversation
  const handleSelectChat = async (sessionId) => {
    try {
      setLoading(true);
      setError("");

      const response = await getMessages(sessionId);

      setActiveSessionId(sessionId);
      setMessages(response.data);
    } catch (error) {
      console.error("Load messages error:", error);
      setError("Unable to load conversation messages.");
    } finally {
      setLoading(false);
    }
  };

  // Delete a conversation
  const handleDeleteChat = async (sessionId) => {
    try {
      await deleteSession(sessionId);

      setConversations((previous) =>
        previous.filter((chat) => chat.id !== sessionId),
      );

      if (activeSessionId === sessionId) {
        setActiveSessionId(null);
        setMessages([]);
      }
    } catch (error) {
      console.error("Delete session error:", error);
      setError("Unable to delete conversation.");
    }
  };

  // Send a question to Spring AI
  const handleSendMessage = async (question) => {
    if (!activeSessionId || loading) {
      setError("Please create or select a conversation first.");
      return;
    }

    const sessionId = activeSessionId;

    const userMessage = {
      role: "user",
      content: question,
    };

    const assistantMessage = {
      role: "assistant",
      content: "",
      sources: [],
    };

    setMessages((previous) => [...previous, userMessage, assistantMessage]);

    setLoading(true);
    setError("");

    try {
      await streamAnswer(sessionId, question, (chunk) => {
        setMessages((previous) => {
          const updated = [...previous];

          const lastMessage = updated[updated.length - 1];

          updated[updated.length - 1] = {
            ...lastMessage,
            content: lastMessage.content + chunk,
          };

          return updated;
        });
      });
    } catch (error) {
      console.error("Streaming error:", error);

      setError(error.message || "Unable to generate AI response.");
    } finally {
      setLoading(false);
    }
  };

  // Upload PDF document
  const handleUploadDocument = async (file) => {
    if (file.type !== "application/pdf") {
      setError("Please select a valid PDF file.");
      return;
    }

    try {
      setUploading(true);
      setError("");

      const response = await uploadDocument(file);

      alert(response.data?.message || "PDF uploaded successfully!");
    } catch (error) {
      console.error("PDF upload error:", error);

      setError(error.response?.data?.message || "PDF upload failed.");
    } finally {
      setUploading(false);
    }
  };

  return (
    <div className="app-container">
      <Sidebar
        conversations={conversations}
        activeSessionId={activeSessionId}
        onNewChat={handleNewChat}
        onSelectChat={handleSelectChat}
        onDeleteChat={handleDeleteChat}
      />

      <ChatWindow
        messages={messages}
        loading={loading}
        uploading={uploading}
        onSendMessage={handleSendMessage}
        onUploadDocument={handleUploadDocument}
      />

      {error && (
        <div className="error-message">
          {error}

          <button onClick={() => setError("")}>×</button>
        </div>
      )}
    </div>
  );
}

export default App;
