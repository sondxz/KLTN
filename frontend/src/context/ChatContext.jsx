import {
  createContext,
  useContext,
  useState,
  useCallback,
  useEffect,
  useRef,
} from "react";
import chatApi from "../api/chatApi";
import documentApi from "../api/documentApi";
import { useAuth } from "./AuthContext";

const ChatContext = createContext(null);

export function ChatProvider({ children }) {
  const { isAuthenticated } = useAuth();
  const [conversations, setConversations] = useState([]);
  const [currentConversationId, setCurrentConversationId] = useState(null);
  const [messages, setMessages] = useState([]);
  const [isLoading, setIsLoading] = useState(false);
  const abortControllerRef = useRef(null);

  // Load conversations when authenticated
  useEffect(() => {
    if (isAuthenticated) {
      loadConversations();
    } else {
      setConversations([]);
      setMessages([]);
      setCurrentConversationId(null);
    }
  }, [isAuthenticated]);

  const loadConversations = useCallback(async () => {
    try {
      const response = await chatApi.getConversations();
      setConversations(response.data.data || []);
    } catch (error) {
      console.error("Failed to load conversations:", error);
    }
  }, []);

  const loadConversationMessages = useCallback(async (conversationId) => {
    try {
      setCurrentConversationId(conversationId);
      const response = await chatApi.getConversationMessages(conversationId);
      const chatMessages = (response.data.data || []).map((msg) => ({
        role: msg.role,
        content: msg.message,
        timestamp: msg.createdAt,
      }));
      setMessages(chatMessages);
    } catch (error) {
      console.error("Failed to load conversation messages:", error);
    }
  }, []);

  const sendMessage = useCallback(
    async (message) => {
      // Add user message immediately
      setMessages((prev) => [...prev, { role: "user", content: message }]);
      setIsLoading(true);

      // Create AbortController for this request
      const controller = new AbortController();
      abortControllerRef.current = controller;

      try {
        const response = await chatApi.sendMessage(
          {
            message,
            conversationId: currentConversationId,
          },
          { signal: controller.signal },
        );

        const data = response.data.data;

        // Update conversation ID if new
        if (!currentConversationId) {
          setCurrentConversationId(data.conversationId);
          loadConversations(); // Refresh conversation list
        }

        // Add bot response
        setMessages((prev) => [
          ...prev,
          {
            role: "assistant",
            content: data.botResponse,
            timestamp: data.createdAt,
          },
        ]);
      } catch (error) {
        if (error.name === "CanceledError" || error.code === "ERR_CANCELED") {
          // User stopped generation
          setMessages((prev) => [
            ...prev,
            {
              role: "assistant",
              content: "Đã dừng tạo câu trả lời.",
              isError: false,
            },
          ]);
        } else {
          setMessages((prev) => [
            ...prev,
            {
              role: "assistant",
              content: "Xin lỗi, đã xảy ra lỗi. Vui lòng thử lại.",
              isError: true,
            },
          ]);
        }
      } finally {
        setIsLoading(false);
        abortControllerRef.current = null;
      }
    },
    [currentConversationId, loadConversations],
  );

  const stopGenerating = useCallback(() => {
    if (abortControllerRef.current) {
      abortControllerRef.current.abort();
      abortControllerRef.current = null;
    }
    setIsLoading(false);
  }, []);

  const uploadDocument = useCallback(async (file) => {
    return documentApi.uploadDocument(file);
  }, []);

  const startNewChat = useCallback(() => {
    setCurrentConversationId(null);
    setMessages([]);
  }, []);

  const deleteConversation = useCallback(
    async (conversationId) => {
      try {
        await chatApi.deleteConversation(conversationId);
        setConversations((prev) => prev.filter((c) => c.id !== conversationId));
        if (currentConversationId === conversationId) {
          setCurrentConversationId(null);
          setMessages([]);
        }
      } catch (error) {
        console.error("Failed to delete conversation:", error);
      }
    },
    [currentConversationId],
  );

  return (
    <ChatContext.Provider
      value={{
        conversations,
        currentConversationId,
        messages,
        isLoading,
        sendMessage,
        stopGenerating,
        uploadDocument,
        loadConversationMessages,
        startNewChat,
        deleteConversation,
        loadConversations,
      }}
    >
      {children}
    </ChatContext.Provider>
  );
}

export function useChat() {
  const context = useContext(ChatContext);
  if (!context) {
    throw new Error("useChat must be used within ChatProvider");
  }
  return context;
}

export default ChatContext;
