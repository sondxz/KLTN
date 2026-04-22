import { FiPlus, FiMessageSquare, FiTrash2, FiLogOut, FiBook, FiSettings, FiX } from 'react-icons/fi';
import { FaLeaf } from 'react-icons/fa';
import { useChat } from '../context/ChatContext';
import { useAuth } from '../context/AuthContext';
import { useNavigate } from 'react-router-dom';

export default function Sidebar({ isOpen, onClose }) {
  const { conversations, currentConversationId, loadConversationMessages, startNewChat, deleteConversation } = useChat();
  const { user, isAdmin, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = async () => {
    await logout();
    navigate('/login');
  };

  return (
    <>
      {/* Overlay for mobile */}
      {isOpen && (
        <div className="fixed inset-0 bg-black/50 z-40 lg:hidden" onClick={onClose} />
      )}

      {/* Sidebar */}
      <div className={`fixed lg:static inset-y-0 left-0 z-50 w-72 bg-gray-900 text-white 
                        flex flex-col transition-transform duration-300 
                        ${isOpen ? 'translate-x-0' : '-translate-x-full lg:translate-x-0'}`}>
        
        {/* Header */}
        <div className="flex items-center justify-between p-4 border-b border-gray-700">
          <div className="flex items-center gap-2">
            <FaLeaf className="text-primary-400 text-xl" />
            <span className="font-semibold text-lg">Dược Liệu VN</span>
          </div>
          <button onClick={onClose} className="lg:hidden p-1 hover:bg-gray-700 rounded">
            <FiX className="text-lg" />
          </button>
        </div>

        {/* New Chat Button */}
        <div className="p-3">
          <button
            onClick={() => { startNewChat(); onClose(); }}
            className="w-full flex items-center gap-2 px-4 py-3 rounded-lg border border-gray-600
                       hover:bg-gray-700 transition-colors duration-200"
          >
            <FiPlus className="text-lg" />
            <span>Cuộc trò chuyện mới</span>
          </button>
        </div>

        {/* Sessions List */}
        <div className="flex-1 overflow-y-auto px-3 pb-3">
          <p className="text-xs text-gray-400 uppercase tracking-wider px-2 mb-2">Lịch sử</p>
          {conversations.length === 0 ? (
            <p className="text-sm text-gray-500 px-2">Chưa có hội thoại</p>
          ) : (
            conversations.map((conv) => (
              <div
                key={conv.id}
                className={`group flex items-center gap-2 px-3 py-2.5 rounded-lg cursor-pointer mb-1
                           transition-colors duration-200
                           ${currentConversationId === conv.id ? 'bg-gray-700' : 'hover:bg-gray-800'}`}
                onClick={() => { loadConversationMessages(conv.id); onClose(); }}
              >
                <FiMessageSquare className="flex-shrink-0 text-gray-400" />
                <span className="flex-1 text-sm truncate">
                  {conv.title || 'Cuộc trò chuyện'}
                </span>
                <button
                  onClick={(e) => { e.stopPropagation(); deleteConversation(conv.id); }}
                  className="opacity-0 group-hover:opacity-100 p-1 hover:text-red-400 transition-all"
                >
                  <FiTrash2 className="text-sm" />
                </button>
              </div>
            ))
          )}
        </div>

        {/* Navigation */}
        <div className="border-t border-gray-700 p-3 space-y-1">
          <button
            onClick={() => { navigate('/herbs'); onClose(); }}
            className="w-full flex items-center gap-2 px-3 py-2.5 rounded-lg hover:bg-gray-700 transition-colors"
          >
            <FiBook className="text-gray-400" />
            <span className="text-sm">Tra cứu dược liệu</span>
          </button>

          {isAdmin && (
            <button
              onClick={() => { navigate('/admin'); onClose(); }}
              className="w-full flex items-center gap-2 px-3 py-2.5 rounded-lg hover:bg-gray-700 transition-colors"
            >
              <FiSettings className="text-gray-400" />
              <span className="text-sm">Quản trị</span>
            </button>
          )}
        </div>

        {/* User Info & Logout */}
        <div className="border-t border-gray-700 p-3">
          <div className="flex items-center gap-3 px-3 py-2">
            {user?.avatarUrl ? (
              <img src={user.avatarUrl} alt="Avatar" className="w-8 h-8 rounded-full object-cover" />
            ) : (
              <div className="w-8 h-8 rounded-full bg-primary-600 flex items-center justify-center text-sm font-semibold">
                {user?.fullName?.charAt(0) || user?.username?.charAt(0)?.toUpperCase() || 'U'}
              </div>
            )}
            <div className="flex-1 min-w-0">
              <p className="text-sm font-medium truncate">{user?.fullName || user?.username}</p>
              <p className="text-xs text-gray-400 truncate">{user?.email}</p>
            </div>
            <button
              onClick={handleLogout}
              className="p-2 hover:bg-gray-700 rounded-lg transition-colors"
              title="Đăng xuất"
            >
              <FiLogOut className="text-gray-400" />
            </button>
          </div>
        </div>
      </div>
    </>
  );
}
