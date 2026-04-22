import axiosClient from './axiosClient';

const herbApi = {
  getAll: (page = 0, size = 10, sortBy = 'name') =>
    axiosClient.get('/herbs', { params: { page, size, sortBy } }),

  getById: (id) => axiosClient.get(`/herbs/${id}`),

  search: (keyword) =>
    axiosClient.get('/herbs/search', { params: { keyword } }),

  // Admin endpoints
  create: (data) => axiosClient.post('/admin/herbs', data),

  update: (id, data) => axiosClient.put(`/admin/herbs/${id}`, data),

  delete: (id) => axiosClient.delete(`/admin/herbs/${id}`),
  
  reEmbedAll: () => axiosClient.post('/admin/herbs/re-embed'),
};

export default herbApi;
