import ReactMarkdown from 'react-markdown';
import { FaUser, FaLeaf } from 'react-icons/fa';

export default function ChatMessage({ message }) {
  const isUser = message.role === 'user';

  return (
    <div className={`chat-message-enter flex gap-4 p-4 ${isUser ? 'bg-white' : 'bg-gray-50'}`}>
      {/* Avatar */}
      <div className={`flex-shrink-0 w-8 h-8 rounded-full flex items-center justify-center ${
        isUser ? 'bg-primary-600' : 'bg-primary-100'
      }`}>
        {isUser ? (
          <FaUser className="text-white text-sm" />
        ) : (
          <FaLeaf className="text-primary-600 text-sm" />
        )}
      </div>

      {/* Content */}
      <div className="flex-1 min-w-0">
        <p className={`text-sm font-semibold mb-1 ${isUser ? 'text-gray-700' : 'text-primary-700'}`}>
          {isUser ? 'Bạn' : 'Chatbot Dược Liệu'}
        </p>
        <div className={`chat-content text-gray-800 leading-relaxed ${message.isError ? 'text-red-500' : ''}`}>
          {isUser ? (
            <p className="whitespace-pre-wrap">{message.content}</p>
          ) : (
            <ReactMarkdown
              components={{
                a: ({ node, ...props }) => (
                  <a {...props} target="_blank" rel="noopener noreferrer" className="text-blue-600 hover:text-blue-800 underline" />
                ),
              }}
            >
              {message.content}
            </ReactMarkdown>
          )}
        </div>
      </div>
    </div>
  );
}
