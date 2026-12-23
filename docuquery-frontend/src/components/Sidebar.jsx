import {
    FaPlus,
    FaRegCommentDots ,
    FaFilePdf,
    FaCog,
    FaSearch,
    FaTrash
} from "react-icons/fa";

function Sidebar({
    conversations,
    activeSessionId,
    onNewChat,
    onSelectChat,
    onDeleteChat
}) {

    return (
        <aside className="sidebar">

            <div className="sidebar-header">
                <div className="brand">
                    <FaFilePdf />
                    <span>DocuQuery</span>
                </div>
            </div>

            <button className="new-chat-btn" onClick={onNewChat}>
                <FaPlus />
                New Chat
            </button>

            <div className="sidebar-search">
                <FaSearch />
                <input placeholder="Search conversations" />
            </div>

            <div className="conversation-section">
                <p className="section-title">YOUR CHATS</p>

                {conversations.map((chat) => (
                    <div
                        key={chat.id}
                        className={`conversation-item ${
                            activeSessionId === chat.id ? "active" : ""
                        }`}
                    >
                        <button
                            className="conversation-select"
                            onClick={() => onSelectChat(chat.id)}
                        >
                            <FaRegCommentDots />
                            <span>{chat.title}</span>
                        </button>

                        <button
                            className="delete-chat-btn"
                            onClick={() => onDeleteChat(chat.id)}
                            title="Delete conversation"
                        >
                            <FaTrash />
                        </button>
                    </div>
                ))}
            </div>

            <div className="sidebar-footer">
                <button>
                    <FaCog />
                    Settings
                </button>
            </div>

        </aside>
    );
}

export default Sidebar;