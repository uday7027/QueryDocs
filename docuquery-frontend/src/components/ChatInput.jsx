
import { useRef, useState } from "react";
import { FaPaperclip, FaArrowUp } from "react-icons/fa";

function ChatInput({ onSend, onUpload, disabled = false, uploading = false }) {

    const [message, setMessage] = useState("");
    const fileInputRef = useRef(null);

    const handleSubmit = (e) => {
        e.preventDefault();

        const trimmedMessage = message.trim();

        if (!trimmedMessage || disabled) return;

        onSend(trimmedMessage);
        setMessage("");
    };

    const handleFileChange = (e) => {
        const file = e.target.files[0];

        if (file && onUpload) {
            onUpload(file);
        }

        // Allows selecting the same file again.
        e.target.value = "";
    };

    return (
        <form className="chat-input-container" onSubmit={handleSubmit}>

            <input
                ref={fileInputRef}
                type="file"
                accept=".pdf,application/pdf"
                hidden
                onChange={handleFileChange}
            />

            <button
                type="button"
                className="attach-btn"
                title="Upload PDF"
                disabled={uploading}
                onClick={() => fileInputRef.current?.click()}
            >
                <FaPaperclip />
            </button>

            <input
                type="text"
                placeholder="Ask anything about your documents..."
                value={message}
                onChange={(e) => setMessage(e.target.value)}
                disabled={disabled}
            />

            <button
                type="submit"
                className="send-btn"
                disabled={!message.trim() || disabled}
            >
                <FaArrowUp />
            </button>

        </form>
    );
}

export default ChatInput;
