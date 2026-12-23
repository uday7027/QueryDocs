import { FaUser, FaRobot } from "react-icons/fa";

function MessageBubble({ message }) {

    const isUser = message.role === "user";

    return (
        <div className={`message-row ${isUser ? "user-row" : "ai-row"}`}>

            <div className={`message-avatar ${isUser ? "user-avatar" : "ai-avatar"}`}>
                {isUser ? <FaUser /> : <FaRobot />}
            </div>

            <div className="message-content">
                <p className="message-role">
                    {isUser ? "You" : "DocuQuery"}
                </p>

                <div className="message-text">
                    {message.content}
                </div>
            </div>

        </div>
    );
}

export default MessageBubble;