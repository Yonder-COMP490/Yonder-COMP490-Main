import { useState, useRef, useEffect } from "react";
import ReactMarkdown from "react-markdown";
import "./AIAssistant.css";
import Yoni from "./Yoni";

function AIAssistant() {
  const [isOpen, setIsOpen] = useState(false);
  const [message, setMessage] = useState("");
  const [messages, setMessages] = useState([]);
  const messagesRef = useRef(null);
  const [isLoading, setIsLoading] = useState(false);

  useEffect(() => {
    if (messagesRef.current) {
      messagesRef.current.scrollTop = messagesRef.current.scrollHeight;
    }
  }, [messages, isOpen]);

  const handleSend = async () => {
    if (message.trim() === "" || isLoading) return;

    const newMessage = {
      sender: "user",
      text: message.trim(),
    };

    setMessages((prev) => [...prev, newMessage]);
    setMessage("");
    setIsLoading(true);

    try {
      const token = sessionStorage.getItem("accessToken");

      let preferences = null;

      if (token) {
        try {
          const preferencesResponse = await fetch(
            "http://localhost:8080/api/categories/me",
            {
              method: "GET",
              headers: {
                Authorization: `Bearer ${token}`,
              },
            },
          );

          if (preferencesResponse.ok) {
            preferences = await preferencesResponse.json();
          } else {
            console.error(
              "Failed to load preferences:",
              preferencesResponse.status,
            );
          }
        } catch (error) {
          console.error("Preferences API error: ", error);
        }
      }
      console.log("User preferences:", preferences);

      const response = await fetch("http://localhost:8000/chat", {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          message: newMessage.text,
          // temporary set up - location by default (if needed)
          //  destination: "Singapore,Singapore",
          preferences: preferences,
          personalized: preferences !== null,
        }),
      });
      console.log("[User] Preferences: ", preferences);
      if (!response.ok) {
        throw new Error(`Request failed: ${response.status}`);
      }

      const data = await response.json();

      const yoniReply = {
        sender: "assistant",
        text: data.reply,
      };

      setMessages((prev) => [...prev, yoniReply]);
    } catch (error) {
      console.error("Yoni API error:", error);

      setMessages((prev) => [
        ...prev,
        {
          sender: "assistant",
          text: "Sorry, something went wrong. Please try again.",
        },
      ]);
    } finally {
      setIsLoading(false);
    }
  };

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
                {msg.sender === "assistant" ? (
                  <ReactMarkdown>{msg.text}</ReactMarkdown>
                ) : (
                  msg.text
                )}
              </div>
            ))}
            {isLoading && (
              <div className="ai-message assistant">Yoni is thinking...</div>
            )}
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
            <button
              onClick={handleSend}
              disabled={isLoading}
              aria-label="Send message"
            >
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
