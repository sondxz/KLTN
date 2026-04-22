import axiosClient from "./axiosClient";

const chatApi = {
  sendMessage: (data, config = {}) => axiosClient.post("/chat", data, config),

  getConversations: () => axiosClient.get("/chat/conversations"),

  getConversationMessages: (conversationId) =>
    axiosClient.get(`/chat/conversations/${conversationId}`),

  deleteConversation: (conversationId) =>
    axiosClient.delete(`/chat/conversations/${conversationId}`),
};

export default chatApi;
