import { useState, useRef, useEffect } from "react";
import "./AIAssistant.css";
import Yoni from "./Yoni";

function AIAssistant() {
  const [isOpen, setIsOpen] = useState(false);
  const [message, setMessage] = useState("");
  const [messages, setMessages] = useState([]);
  const messagesRef = useRef(null);

  useEffect(() => {
    if (messagesRef.current) {
      messagesRef.current.scrollTop = messagesRef.current.scrollHeight;
    }
  }, [messages, isOpen]);

  const handleSend = () => {
    if (message.trim() === "") return;

    const newMessage = {
      sender: "user",
      text: message,
    };

    const yoniReply = {
      sender: "assistant",
      text: "Hi! I'm Yoni. Lets plan your next adventure!",
    };

    setMessages([...messages, newMessage, yoniReply]);
    setMessage("");
  };
  //   console.log("messages: ", messages);

  return (
    <>
      {isOpen && (
        <div className="ai-chat">
          <div className="ai-chat-messages" ref={messagesRef}>
            {messages.length === 0 && (
              <div className="ai-chat-welcome">
                <Yoni />
                <h3>Hi, I'm Yoni!</h3>
                <p>Where are we going next?</p>
              </div>
            )}

            {messages.map((msg, index) => (
              <div key={index} className={`ai-message ${msg.sender}`}>
                {msg.text}
              </div>
            ))}
          </div>
          <div className="ai-chat-input">
            <input
              type="text"
              placeholder="Let's plan your adventure ..."
              value={message}
              onChange={(e) => setMessage(e.target.value)}
              onKeyDown={(e) => {
                if (e.key === "Enter") {
                  handleSend();
                }
              }}
            />
            <button onClick={handleSend} aria-label="Send message">
              <svg
                width="18"
                height="18"
                viewBox="0 0 24 24"
                fill="none"
                stroke="currentColor"
                strokeWidth="2"
                strokeLinecap="round"
                strokeLinejoin="round"
                aria-hidden="true"
              >
                <path d="M12 19 V5 M5 12 L12 5 L19 12" />
              </svg>
            </button>
          </div>
        </div>
      )}

      <button
        className="ai-assistant"
        onClick={() => setIsOpen(!isOpen)}
        aria-label={isOpen ? "Close Yoni" : "Open Yoni"}
        aria-expanded={isOpen}
      >
        <Yoni />
      </button>
    </>
  );
}

export default AIAssistant;
