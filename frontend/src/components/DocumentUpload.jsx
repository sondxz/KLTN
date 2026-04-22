import { useState } from 'react';
import { FiFileText, FiTrash2, FiUpload, FiChevronDown, FiChevronUp, FiCheckCircle, FiAlertCircle, FiLoader } from 'react-icons/fi';
import { useChat } from '../context/ChatContext';

function FileStatusIcon({ status }) {
  if (status === 'READY') return <FiCheckCircle className="text-green-400 flex-shrink-0" title="Sẵn sàng" />;
  if (status === 'FAILED') return <FiAlertCircle className="text-red-400 flex-shrink-0" title="Thất bại" />;
  return <FiLoader className="text-yellow-400 flex-shrink-0 animate-spin" title="Đang xử lý" />;
}

function formatFileSize(bytes) {
  if (!bytes) return '';
  if (bytes < 1024) return `${bytes} B`;
  if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`;
  return `${(bytes / (1024 * 1024)).toFixed(1)} MB`;
}

export default function DocumentUpload() {
  const { documents, isUploading, uploadProgress, uploadDocument, deleteDocument } = useChat();
  const [expanded, setExpanded] = useState(true);
  const [deletingId, setDeletingId] = useState(null);

  const handleDelete = async (id) => {
    setDeletingId(id);
    try {
      await deleteDocument(id);
    } finally {
      setDeletingId(null);
    }
  };

  return (
    <div className="border-t border-gray-700 px-3 py-3">
      {/* Header row */}
      <button
        onClick={() => setExpanded((p) => !p)}
        className="w-full flex items-center justify-between px-2 py-1.5 rounded hover:bg-gray-800 transition-colors mb-1"
      >
        <div className="flex items-center gap-2">
          <FiUpload className="text-gray-400 text-sm" />
          <span className="text-xs text-gray-400 uppercase tracking-wider font-medium">
            Tài liệu của tôi
          </span>
          {documents.length > 0 && (
            <span className="text-xs bg-primary-600 text-white rounded-full px-1.5 py-0.5 leading-none">
              {documents.length}
            </span>
          )}
        </div>
        {expanded ? (
          <FiChevronUp className="text-gray-500 text-sm" />
        ) : (
          <FiChevronDown className="text-gray-500 text-sm" />
        )}
      </button>

      {expanded && (
        <div className="space-y-1">
          {/* Upload progress */}
          {isUploading && (
            <div className="px-2 py-2">
              <div className="flex items-center gap-2 text-xs text-gray-400 mb-1.5">
                <FiLoader className="animate-spin" />
                <span>Đang xử lý tài liệu... {uploadProgress > 0 ? `${uploadProgress}%` : ''}</span>
              </div>
              <div className="h-1 bg-gray-700 rounded-full overflow-hidden">
                <div
                  className="h-full bg-primary-500 rounded-full transition-all duration-300"
                  style={{ width: `${uploadProgress || 30}%` }}
                />
              </div>
            </div>
          )}

          {/* Document list */}
          {documents.length === 0 && !isUploading ? (
            <p className="text-xs text-gray-600 px-2 py-1">
              Chưa có tài liệu. Dùng nút 📎 trong chat để upload.
            </p>
          ) : (
            documents.map((doc) => (
              <div
                key={doc.id}
                className="group flex items-start gap-2 px-2 py-2 rounded-lg hover:bg-gray-800 transition-colors"
              >
                <FiFileText className="text-gray-400 flex-shrink-0 mt-0.5" />
                <div className="flex-1 min-w-0">
                  <p className="text-xs text-gray-200 truncate" title={doc.fileName}>
                    {doc.fileName}
                  </p>
                  <p className="text-xs text-gray-500">
                    {doc.fileType} · {formatFileSize(doc.fileSize)}
                    {doc.chunkCount != null && ` · ${doc.chunkCount} đoạn`}
                  </p>
                </div>
                <FileStatusIcon status={doc.status} />
                <button
                  onClick={() => handleDelete(doc.id)}
                  disabled={deletingId === doc.id}
                  className="opacity-0 group-hover:opacity-100 p-1 hover:text-red-400 text-gray-500
                             transition-all disabled:opacity-50"
                  title="Xóa tài liệu"
                >
                  <FiTrash2 className="text-sm" />
                </button>
              </div>
            ))
          )}
        </div>
      )}
    </div>
  );
}
