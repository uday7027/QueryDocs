import { FaFilePdf } from "react-icons/fa";
import MessageBubble from "./MessageBubble";
import ChatInput from "./ChatInput";
// import FileUpload from "./FileUpload";

function ChatWindow({
  messages,
  loading,
  uploading,
  onSendMessage,
  onUploadDocument,
}) {
  return (
    <main className="chat-window">
      {/* <FileUpload /> */}
      <header className="chat-header">
        <div>
          <h3>Document Assistant</h3>
          <span>Ask questions about your PDFs</span>
        </div>

        <div className="status">
          <span className="status-dot"></span>
          AI Ready
        </div>
      </header>

      <section className="chat-content">
        {messages.length === 0 ? (
          <div className="welcome-screen">
            <div className="welcome-icon">
              <FaFilePdf />
            </div>

            <h1>Welcome to DocuQuery</h1>

            <p>
              Upload your documents and start asking questions about their
              contents.
            </p>
          </div>
        ) : (
          <div className="messages-container">
            {messages.map((message, index) => (
              <MessageBubble key={index} message={message} />
            ))}
          </div>
        )}

        {loading && <p className="loading-message">Loading conversation...</p>}
      </section>

      <footer className="chat-footer">
        <ChatInput
          onSend={onSendMessage}
          onUpload={onUploadDocument}
          disabled={loading}
          uploading={uploading}
        />

        <p>
          DocuQuery can make mistakes. Verify important information with your
          original documents.
        </p>
      </footer>
    </main>
  );
}

export default ChatWindow;
