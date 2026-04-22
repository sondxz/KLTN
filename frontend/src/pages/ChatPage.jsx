import { useRef, useEffect, useState, useCallback } from "react";
import { FiMenu } from "react-icons/fi";
import { FaLeaf } from "react-icons/fa";
import ChatMessage from "../components/ChatMessage";
import ChatInput from "../components/ChatInput";
import LoadingDots from "../components/LoadingDots";
import Sidebar from "../components/Sidebar";
import { useChat } from "../context/ChatContext";

const SUGGESTIONS = [
  "🌿 Nghệ vàng có công dụng gì?",
  "🍵 Cách sử dụng gừng chữa cảm lạnh?",
  "🌱 Sâm Ngọc Linh quý hiếm như thế nào?",
  "💊 Atiso có tác dụng gì cho gan?",
];

export default function ChatPage() {
  const { messages, isLoading, sendMessage, stopGenerating, uploadDocument } = useChat();
  const messagesEndRef = useRef(null);
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const [uploadFeedback, setUploadFeedback] = useState(null); // { type: 'success'|'error', text }

  const inferKeywordFromFileName = (fileName) => {
    const noExt = fileName.replace(/\.[^.]+$/, "");
    return noExt
      .replace(/[_-]+/g, " ")
      .replace(/\s+/g, " ")
      .trim();
  };

  const handleUploadFile = useCallback(async (file) => {
    try {
      if (file.type?.startsWith("image/")) {
        const inferredKeyword = inferKeywordFromFileName(file.name);
        const query = inferredKeyword
          ? `Tìm dược liệu liên quan đến ảnh "${inferredKeyword}" và cho tôi công dụng chính.`
          : "Tìm dược liệu có thể liên quan đến ảnh này và cho tôi công dụng chính.";
        await sendMessage(query);
        setUploadFeedback({
          type: "success",
          text: `✅ Đã nhận ảnh "${file.name}" và gửi truy vấn tìm kiếm dược liệu.`,
        });
      } else {
        await uploadDocument(file);
        setUploadFeedback({
          type: "success",
          text: `✅ "${file.name}" đã được tải lên và tạo embedding thành công!`,
        });
      }
    } catch {
      setUploadFeedback({ type: 'error', text: `❌ Lỗi khi xử lý "${file.name}". Vui lòng thử lại.` });
    }
    setTimeout(() => setUploadFeedback(null), 5000);
  }, [uploadDocument, sendMessage]);

  // Auto scroll to bottom
  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: "smooth" });
  }, [messages, isLoading]);

  return (
    <div className="flex h-screen bg-white">
      {/* Sidebar */}
      <Sidebar isOpen={sidebarOpen} onClose={() => setSidebarOpen(false)} />

      {/* Main Chat Area */}
      <div className="flex-1 flex flex-col min-w-0">
        {/* Header */}
        <header className="flex items-center gap-3 px-4 py-3 border-b border-gray-200 bg-white">
          <button
            onClick={() => setSidebarOpen(true)}
            className="lg:hidden p-2 hover:bg-gray-100 rounded-lg transition-colors"
          >
            <FiMenu className="text-xl" />
          </button>
          <FaLeaf className="text-primary-600 text-xl" />
          <h1 className="font-semibold text-gray-800">
            Chatbot Dược Liệu Việt Nam
          </h1>
        </header>

        {/* Messages Area */}
        <div className="flex-1 overflow-y-auto">
          {messages.length === 0 ? (
            /* Welcome screen */
            <div className="flex flex-col items-center justify-center h-full px-4">
              <div className="w-20 h-20 rounded-full bg-primary-100 flex items-center justify-center mb-6">
                <FaLeaf className="text-primary-600 text-4xl" />
              </div>
              <h2 className="text-2xl font-bold text-gray-800 mb-2">
                Xin chào! 👋
              </h2>
              <p className="text-gray-500 text-center max-w-md mb-8">
                Tôi là Chatbot chuyên về cây dược liệu Việt Nam. Hãy hỏi tôi bất
                cứ điều gì về công dụng, cách dùng, hoặc tác dụng phụ của các
                loại dược liệu.
              </p>

              {/* Suggestions */}
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 w-full max-w-lg">
                {SUGGESTIONS.map((suggestion, index) => (
                  <button
                    key={index}
                    onClick={() => sendMessage(suggestion)}
                    className="px-4 py-3 text-sm text-left border border-gray-200 rounded-xl 
                               hover:bg-primary-50 hover:border-primary-300 transition-all duration-200"
                  >
                    {suggestion}
                  </button>
                ))}
              </div>
            </div>
          ) : (
            /* Chat messages */
            <div className="max-w-3xl mx-auto">
              {messages.map((message, index) => (
                <ChatMessage key={index} message={message} />
              ))}
              {isLoading && (
                <div className="flex gap-4 p-4 bg-gray-50">
                  <div className="w-8 h-8 rounded-full bg-primary-100 flex items-center justify-center">
                    <FaLeaf className="text-primary-600 text-sm" />
                  </div>
                  <div>
                    <p className="text-sm font-semibold text-primary-700 mb-1">
                      Chatbot Dược Liệu
                    </p>
                    <div className="flex items-center gap-2 text-gray-500 text-sm">
                      <LoadingDots />
                      <span>Bot đang gõ...</span>
                    </div>
                  </div>
                </div>
              )}
              <div ref={messagesEndRef} />
            </div>
          )}
        </div>

        {/* Upload Feedback Toast */}
        {uploadFeedback && (
          <div className={`mx-auto max-w-3xl px-4 py-2 mx-4 rounded-lg text-sm
            ${uploadFeedback.type === 'success' ? 'bg-green-50 text-green-800 border border-green-200' : 'bg-red-50 text-red-800 border border-red-200'}`}>
            {uploadFeedback.text}
          </div>
        )}

        {/* Chat Input */}
        <ChatInput
          onSend={sendMessage}
          onUploadFile={handleUploadFile}
          onStop={stopGenerating}
          disabled={isLoading}
          isLoading={isLoading}
        />
      </div>
    </div>
  );
}
