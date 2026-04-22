import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { FiArrowLeft, FiPlus, FiEdit2, FiTrash2, FiX } from 'react-icons/fi';
import { FaLeaf } from 'react-icons/fa';
import herbApi from '../api/herbApi';

const EMPTY_FORM = {
  name: '',
  scientificName: '',
  genus: '',
  family: '',
  description: '',
  usages: '',
  indication: '',
  contraindication: '',
  partsUsed: '',
  distribution: '',
  preparation: '',
  sideEffects: '',
  imageUrl: '',
};

export default function AdminPage() {
  const [herbs, setHerbs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [editingId, setEditingId] = useState(null);
  const [formData, setFormData] = useState(EMPTY_FORM);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const navigate = useNavigate();

  useEffect(() => {
    loadHerbs();
  }, []);

  const loadHerbs = async () => {
    setLoading(true);
    try {
      const response = await herbApi.getAll(0, 100);
      setHerbs(response.data.data.content || []);
    } catch (error) {
      console.error('Failed to load herbs:', error);
    } finally {
      setLoading(false);
    }
  };

  const openCreateForm = () => {
    setFormData(EMPTY_FORM);
    setEditingId(null);
    setShowForm(true);
    setError('');
  };

  const openEditForm = (herb) => {
    setFormData({
      name: herb.name || '',
      scientificName: herb.scientificName || '',
      genus: herb.genus || '',
      family: herb.family || '',
      description: herb.description || '',
      usages: herb.usages || '',
      indication: herb.indication || '',
      contraindication: herb.contraindication || '',
      partsUsed: herb.partsUsed || '',
      distribution: herb.distribution || '',
      preparation: herb.preparation || '',
      sideEffects: herb.sideEffects || '',
      imageUrl: herb.imageUrl || '',
    });
    setEditingId(herb.id);
    setShowForm(true);
    setError('');
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSaving(true);

    try {
      if (editingId) {
        await herbApi.update(editingId, formData);
      } else {
        await herbApi.create(formData);
      }
      setShowForm(false);
      loadHerbs();
    } catch (err) {
      setError(err.response?.data?.message || 'Lưu thất bại. Vui lòng thử lại.');
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Bạn có chắc chắn muốn xóa dược liệu này?')) return;

    try {
      await herbApi.delete(id);
      loadHerbs();
    } catch (error) {
      alert('Xóa thất bại');
    }
  };

  const handleReEmbed = async () => {
    if (!window.confirm('Hành động này sẽ xóa toàn bộ vector cũ và tạo lại mới. Quá trình này có thể mất vài phút. Bạn có chắc chắn?')) return;
    
    setLoading(true);
    try {
      const response = await herbApi.reEmbedAll();
      alert(response.data.message || 'Đã bắt đầu quá trình tạo lại vector.');
      loadHerbs();
    } catch (error) {
      console.error('Failed to re-embed:', error);
      alert('Lỗi: ' + (error.response?.data?.message || 'Không thể tạo lại vector.'));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-gray-50">
      {/* Header */}
      <header className="bg-white border-b border-gray-200 sticky top-0 z-10">
        <div className="max-w-6xl mx-auto px-4 py-4 flex items-center justify-between">
          <div className="flex items-center gap-4">
            <button onClick={() => navigate('/chat')} className="p-2 hover:bg-gray-100 rounded-lg">
              <FiArrowLeft className="text-xl" />
            </button>
            <FaLeaf className="text-primary-600 text-2xl" />
            <h1 className="text-xl font-bold text-gray-800">Quản lý Dược Liệu</h1>
          </div>
          <div className="flex items-center gap-3">
            <button
              onClick={handleReEmbed}
              disabled={loading}
              className="flex items-center gap-2 px-4 py-2 border border-primary-600 text-primary-600 rounded-xl
                         hover:bg-primary-50 transition-colors disabled:opacity-50"
              title="Tạo lại toàn bộ Vector Embedding cho RAG"
            >
              {loading ? 'Đang xử lý...' : 'Đồng bộ Vector'}
            </button>
            <button
              onClick={openCreateForm}
              className="flex items-center gap-2 px-4 py-2 bg-primary-600 text-white rounded-xl
                         hover:bg-primary-700 transition-colors"
            >
              <FiPlus /> Thêm mới
            </button>
          </div>
        </div>
      </header>

      <div className="max-w-6xl mx-auto px-4 py-6">
        {loading ? (
          <div className="flex justify-center py-12">
            <div className="animate-spin rounded-full h-12 w-12 border-t-2 border-b-2 border-primary-600"></div>
          </div>
        ) : (
          <div className="bg-white rounded-xl shadow-sm overflow-hidden">
            <table className="w-full">
              <thead className="bg-gray-50 border-b border-gray-200">
                <tr>
                  <th className="text-left px-4 py-3 text-sm font-semibold text-gray-600">Tên</th>
                  <th className="text-left px-4 py-3 text-sm font-semibold text-gray-600 hidden md:table-cell">Tên khoa học</th>
                  <th className="text-left px-4 py-3 text-sm font-semibold text-gray-600 hidden lg:table-cell">Họ</th>
                  <th className="text-right px-4 py-3 text-sm font-semibold text-gray-600">Thao tác</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-100">
                {herbs.map((herb) => (
                  <tr key={herb.id} className="hover:bg-gray-50 transition-colors">
                    <td className="px-4 py-3">
                      <div className="flex items-center gap-2">
                        <FaLeaf className="text-primary-500 flex-shrink-0" />
                        <span className="font-medium text-gray-800">{herb.name}</span>
                      </div>
                    </td>
                    <td className="px-4 py-3 text-gray-600 italic hidden md:table-cell">{herb.scientificName}</td>
                    <td className="px-4 py-3 text-gray-600 hidden lg:table-cell">{herb.family}</td>
                    <td className="px-4 py-3 text-right">
                      <div className="flex items-center justify-end gap-2">
                        <button
                          onClick={() => openEditForm(herb)}
                          className="p-2 text-blue-600 hover:bg-blue-50 rounded-lg transition-colors"
                        >
                          <FiEdit2 />
                        </button>
                        <button
                          onClick={() => handleDelete(herb.id)}
                          className="p-2 text-red-600 hover:bg-red-50 rounded-lg transition-colors"
                        >
                          <FiTrash2 />
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
            {herbs.length === 0 && (
              <div className="text-center py-12 text-gray-500">Chưa có dữ liệu dược liệu</div>
            )}
          </div>
        )}
      </div>

      {/* Form Modal */}
      {showForm && (
        <div className="fixed inset-0 bg-black/50 z-50 flex items-center justify-center p-4"
             onClick={() => setShowForm(false)}>
          <div className="bg-white rounded-2xl max-w-2xl w-full max-h-[90vh] overflow-y-auto"
               onClick={(e) => e.stopPropagation()}>
            <div className="sticky top-0 bg-white border-b px-6 py-4 flex items-center justify-between rounded-t-2xl">
              <h2 className="text-lg font-bold text-gray-800">
                {editingId ? 'Sửa dược liệu' : 'Thêm dược liệu mới'}
              </h2>
              <button onClick={() => setShowForm(false)} className="p-2 hover:bg-gray-100 rounded-lg">
                <FiX className="text-xl" />
              </button>
            </div>

            <form onSubmit={handleSubmit} className="px-6 py-4 space-y-4">
              {error && (
                <div className="p-3 bg-red-50 border border-red-200 text-red-600 rounded-lg text-sm">{error}</div>
              )}

              <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Tên dược liệu *</label>
                  <input
                    type="text"
                    value={formData.name}
                    onChange={(e) => setFormData({ ...formData, name: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                    required
                  />
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Chi (Genus)</label>
                  <input
                    type="text"
                    value={formData.genus}
                    onChange={(e) => setFormData({ ...formData, genus: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                  />
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Tên khoa học</label>
                  <input
                    type="text"
                    value={formData.scientificName}
                    onChange={(e) => setFormData({ ...formData, scientificName: e.target.value })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                  />
                </div>
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Họ thực vật</label>
                <input
                  type="text"
                  value={formData.family}
                  onChange={(e) => setFormData({ ...formData, family: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Mô tả</label>
                <textarea
                  value={formData.description}
                  onChange={(e) => setFormData({ ...formData, description: e.target.value })}
                  rows={2}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                />
              </div>

              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Công dụng</label>
                  <textarea
                    value={formData.usages}
                    onChange={(e) => setFormData({ ...formData, usages: e.target.value })}
                    rows={3}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                  />
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Chỉ định</label>
                  <textarea
                    value={formData.indication}
                    onChange={(e) => setFormData({ ...formData, indication: e.target.value })}
                    rows={3}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                  />
                </div>
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Chống chỉ định</label>
                <textarea
                  value={formData.contraindication}
                  onChange={(e) => setFormData({ ...formData, contraindication: e.target.value })}
                  rows={2}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Công dụng</label>
                <textarea
                  value={formData.usages}
                  onChange={(e) => setFormData({ ...formData, usages: e.target.value })}
                  rows={3}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Bộ phận dùng</label>
                <textarea
                  value={formData.partsUsed}
                  onChange={(e) => setFormData({ ...formData, partsUsed: e.target.value })}
                  rows={2}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Vùng phân bố</label>
                <textarea
                  value={formData.distribution}
                  onChange={(e) => setFormData({ ...formData, distribution: e.target.value })}
                  rows={3}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Cách dùng</label>
                <textarea
                  value={formData.preparation}
                  onChange={(e) => setFormData({ ...formData, preparation: e.target.value })}
                  rows={3}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Tác dụng phụ</label>
                <textarea
                  value={formData.sideEffects}
                  onChange={(e) => setFormData({ ...formData, sideEffects: e.target.value })}
                  rows={2}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">URL ảnh</label>
                <input
                  type="text"
                  value={formData.imageUrl}
                  onChange={(e) => setFormData({ ...formData, imageUrl: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                />
              </div>

              <div className="flex gap-3 pt-4">
                <button
                  type="submit"
                  disabled={saving}
                  className="flex-1 py-3 bg-primary-600 text-white rounded-xl font-medium
                             hover:bg-primary-700 disabled:bg-gray-300 transition-colors"
                >
                  {saving ? 'Đang lưu...' : editingId ? 'Cập nhật' : 'Thêm mới'}
                </button>
                <button
                  type="button"
                  onClick={() => setShowForm(false)}
                  className="px-6 py-3 border border-gray-300 rounded-xl font-medium hover:bg-gray-50 transition-colors"
                >
                  Hủy
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
