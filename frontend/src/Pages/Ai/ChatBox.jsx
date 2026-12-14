import React, { useState } from 'react'
import { api } from '../../customHooks/api'

const ChatBox = () => {

    const [text, setText] = useState("");
    const [messages, setMessages] = useState([]);
    const [loading, setLoading] = useState(false);
    const [conversationId, setConversationId] = useState(null);

    const handleSend = async (e) => {
        if (e) e.preventDefault();
        if (!text.trim() || loading) return;
        const messageToSend = text.trim();
        setLoading(true);
        setText("");
        setMessages((prev) => [...prev, { role: "user", content: messageToSend }]);
        try {
            const res = await api.post("ai/chat", {
                conversationId,
                message: messageToSend,
            });
            console.log(res.data);
            setConversationId(res.data.conversationId);
            if (Array.isArray(res.data.messages)) {
                setMessages(res.data.messages);
                console.log(res?.data?.message);
                
            } else {
                setMessages((prev) => [...prev, { role: "assistant", content: res.data.response }]);
                console.log(res?.data?.response);

            }
        } catch (e) {
            setMessages((prev) => [...prev, { role: "assistant", content: "Error: backend ku connect aagala" }]);
        }
        setLoading(false);
    };

    return (
        <div className="chat-box flex flex-col gap-4 h-full justify-between p-4 max-w-2xl mx-auto w-full">
            <div className="flex flex-col gap-3 overflow-y-auto flex-1">
                {messages.map((msg, idx) => (
                    <div
                        key={msg.id || idx}
                        className={`p-3 rounded-lg max-w-[80%] whitespace-pre-wrap ${
                            msg.role === "user"
                                ? "bg-blue-500 text-white self-end"
                                : "bg-gray-100 text-gray-900 self-start"
                        }`}
                    >
                        {msg.content}
                    </div>
                ))}
                {loading && (
                    <div className="p-3 rounded-lg bg-gray-100 text-gray-500 self-start">
                        Thinking...
                    </div>
                )}
            </div>

            <form onSubmit={handleSend} className="flex items-center gap-2">
                <input
                    className="border border-gray-300 rounded py-2 px-3 flex-1"
                    value={text}
                    onChange={(e) => setText(e.target.value)}
                    placeholder="Edhaavadhu kelunga..."
                    autoFocus
                    autoComplete="off"
                />
                <button
                    type="submit"
                    className="bg-blue-500 text-white py-2 px-4 rounded cursor-pointer disabled:opacity-50"
                    disabled={loading}
                >
                    Send
                </button>
            </form>
        </div>
    );
}
export default ChatBox