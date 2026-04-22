import { useRef, useState } from 'react';
import { FiPaperclip, FiSend, FiSquare } from 'react-icons/fi';

export default function ChatInput({ onSend, onUploadFile, onStop, disabled, isLoading }) {
  const [message, setMessage] = useState('');
  const fileInputRef = useRef(null);

  const handleSubmit = (e) => {
    e.preventDefault();
    const trimmed = message.trim();
    if (trimmed && !disabled) {
      onSend(trimmed);
      setMessage('');
    }
  };

  const handleImagePick = (e) => {
    const file = e.target.files?.[0];
    if (file && onUploadFile && !disabled) {
      onUploadFile(file);
    }
    // Reset input to allow selecting the same file again.
    e.target.value = '';
  };

  return (
    <form onSubmit={handleSubmit} className="border-t border-gray-200 bg-white p-4">
      <div className="max-w-3xl mx-auto flex items-center gap-3">
        <input
          ref={fileInputRef}
          type="file"
          accept="image/*,.pdf,.doc,.docx,application/pdf,application/vnd.openxmlformats-officedocument.wordprocessingml.document"
          onChange={handleImagePick}
          className="hidden"
          disabled={disabled}
        />

        <button
          type="button"
          onClick={() => fileInputRef.current?.click()}
          disabled={disabled || isLoading}
          title="Ghim tệp để tìm kiếm"
          aria-label="Ghim tệp"
          className="flex-shrink-0 w-12 h-12 rounded-xl border border-gray-300 text-gray-600
                     flex items-center justify-center hover:bg-gray-50 hover:border-primary-400 hover:text-primary-600
                     disabled:bg-gray-100 disabled:text-gray-400 disabled:cursor-not-allowed
                     transition-colors duration-200"
        >
          <FiPaperclip className="text-lg" />
        </button>

        <div className="flex-1">
          <input
            type="text"
            value={message}
            onChange={(e) => setMessage(e.target.value)}
            placeholder="Hỏi về cây dược liệu Việt Nam..."
            disabled={disabled || isLoading}
            className="w-full h-12 rounded-xl border border-gray-300 px-4
                       focus:outline-none focus:ring-2 focus:ring-primary-500 focus:border-transparent
                       disabled:bg-gray-100 disabled:cursor-not-allowed"
          />
        </div>

        {isLoading ? (
          <button
            type="button"
            onClick={onStop}
            title="Dừng trả lời"
            aria-label="Dừng trả lời"
            className="flex-shrink-0 h-12 px-4 rounded-xl bg-red-600 text-white
                       flex items-center justify-center hover:bg-red-700 transition-colors duration-200"
          >
            <FiSquare className="text-base" />
          </button>
        ) : (
          <button
            type="submit"
            disabled={disabled || !message.trim()}
            className="flex-shrink-0 w-12 h-12 rounded-xl bg-primary-600 text-white
                       flex items-center justify-center hover:bg-primary-700
                       disabled:bg-gray-300 disabled:cursor-not-allowed
                       transition-colors duration-200"
          >
            <FiSend className="text-lg" />
          </button>
        )}
      </div>
    </form>
  );
}
