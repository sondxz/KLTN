import {
  render,
  screen,
  fireEvent,
  waitFor,
  act,
} from "@testing-library/react";
import { describe, it, expect, vi, beforeEach } from "vitest";
import { ChatProvider, useChat } from "../../context/ChatContext";
import { AuthProvider } from "../../context/AuthContext";
import chatApi from "../../api/chatApi";

// Mock chatApi
vi.mock("../../api/chatApi", () => ({
  default: {
    getConversations: vi.fn(),
    getConversationMessages: vi.fn(),
    sendMessage: vi.fn(),
    deleteConversation: vi.fn(),
  },
}));

// Mock AuthContext to provide isAuthenticated
vi.mock("../../context/AuthContext", () => ({
  AuthProvider: ({ children }) => children,
  useAuth: () => ({
    isAuthenticated: true,
    user: { username: "testuser", roles: ["ROLE_USER"] },
  }),
}));

// Test consumer component
function TestConsumer() {
  const {
    conversations,
    messages,
    isLoading,
    sendMessage,
    stopGenerating,
    startNewChat,
    currentConversationId,
  } = useChat();

  return (
    <div>
      <span data-testid="conversation-count">{conversations.length}</span>
      <span data-testid="message-count">{messages.length}</span>
      <span data-testid="loading">{isLoading ? "loading" : "idle"}</span>
      <span data-testid="current-conversation">{currentConversationId || "none"}</span>
      <button data-testid="send-btn" onClick={() => sendMessage("Xin chào")}>
        Send
      </button>
      <button data-testid="stop-btn" onClick={stopGenerating}>
        Stop
      </button>
      <button data-testid="new-chat-btn" onClick={startNewChat}>
        New
      </button>
      {messages.map((msg, i) => (
        <div key={i} data-testid={`msg-${i}`}>
          {msg.role}: {msg.content}
        </div>
      ))}
    </div>
  );
}

describe("ChatContext", () => {
  beforeEach(() => {
    vi.clearAllMocks();
    chatApi.getConversations.mockResolvedValue({
      data: { data: [{ id: 1, title: "Conv 1" }, { id: 2, title: "Conv 2" }] },
    });
  });

  it("load conversations khi authenticated", async () => {
    render(
      <ChatProvider>
        <TestConsumer />
      </ChatProvider>,
    );

    await waitFor(() => {
      expect(screen.getByTestId("conversation-count")).toHaveTextContent("2");
    });
  });

  it("gửi tin nhắn và nhận phản hồi", async () => {
    chatApi.sendMessage.mockResolvedValueOnce({
      data: {
        data: {
          conversationId: 1,
          botResponse: "Xin chào! Tôi có thể giúp gì?",
          createdAt: "2024-01-01T00:00:00",
        },
      },
    });

    render(
      <ChatProvider>
        <TestConsumer />
      </ChatProvider>,
    );

    await waitFor(() => {
      expect(chatApi.getConversations).toHaveBeenCalled();
    });

    fireEvent.click(screen.getByTestId("send-btn"));

    // User message appears immediately
    await waitFor(() => {
      expect(screen.getByTestId("msg-0")).toHaveTextContent("user: Xin chào");
    });

    // Bot response appears after API resolves
    await waitFor(() => {
      expect(screen.getByTestId("msg-1")).toHaveTextContent(
        "assistant: Xin chào! Tôi có thể giúp gì?",
      );
    });
  });

  it("hiển thị lỗi khi gửi tin nhắn thất bại", async () => {
    chatApi.sendMessage.mockRejectedValueOnce(new Error("Network error"));

    render(
      <ChatProvider>
        <TestConsumer />
      </ChatProvider>,
    );

    await waitFor(() => {
      expect(chatApi.getConversations).toHaveBeenCalled();
    });

    fireEvent.click(screen.getByTestId("send-btn"));

    await waitFor(() => {
      expect(screen.getByTestId("msg-1")).toHaveTextContent(
        "Xin lỗi, đã xảy ra lỗi. Vui lòng thử lại.",
      );
    });
  });

  it("startNewChat xóa messages và conversation", async () => {
    chatApi.sendMessage.mockResolvedValueOnce({
      data: {
        data: {
          conversationId: 1,
          botResponse: "Hello",
          createdAt: "2024-01-01",
        },
      },
    });

    render(
      <ChatProvider>
        <TestConsumer />
      </ChatProvider>,
    );

    await waitFor(() => {
      expect(chatApi.getConversations).toHaveBeenCalled();
    });

    // Send a message first
    fireEvent.click(screen.getByTestId("send-btn"));
    await waitFor(() => {
      expect(screen.getByTestId("message-count")).toHaveTextContent("2");
    });

    // Start new chat
    fireEvent.click(screen.getByTestId("new-chat-btn"));

    expect(screen.getByTestId("message-count")).toHaveTextContent("0");
    expect(screen.getByTestId("current-conversation")).toHaveTextContent("none");
  });

  it("useChat throw error khi dùng ngoài Provider", () => {
    const spy = vi.spyOn(console, "error").mockImplementation(() => {});

    const ThrowComponent = () => {
      useChat();
      return null;
    };

    expect(() => render(<ThrowComponent />)).toThrow();
    spy.mockRestore();
  });
});
