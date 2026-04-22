import axiosClient from "./axiosClient";

const documentApi = {
  /**
   * Upload file PDF hoặc DOCX (multipart/form-data)
   * @param {File} file
   * @param {Function} onUploadProgress - callback theo dõi tiến độ upload
   */
  uploadDocument: (file, onUploadProgress) => {
    const formData = new FormData();
    formData.append("file", file);
    return axiosClient.post("/documents/upload", formData, {
      headers: { "Content-Type": "multipart/form-data" },
      onUploadProgress,
    });
  },

  /** Lấy danh sách tài liệu đã upload */
  getDocuments: () => axiosClient.get("/documents"),

  /** Xóa tài liệu theo id */
  deleteDocument: (id) => axiosClient.delete(`/documents/${id}`),
};

export default documentApi;
