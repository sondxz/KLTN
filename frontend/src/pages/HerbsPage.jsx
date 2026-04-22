import { useState, useEffect, useCallback } from "react";
import { useNavigate } from "react-router-dom";
import { FiSearch, FiArrowLeft, FiX } from "react-icons/fi";
import { FaLeaf } from "react-icons/fa";
import HerbCard from "../components/HerbCard";
import herbApi from "../api/herbApi";
import useDebounce from "../hooks/useDebounce";

export default function HerbsPage() {
  const [herbs, setHerbs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState("");
  const [selectedHerb, setSelectedHerb] = useState(null);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const navigate = useNavigate();

  // Debounce search input - tự động tìm kiếm sau 400ms ngừng gõ
  const debouncedSearch = useDebounce(search, 400);

  const loadHerbs = useCallback(async () => {
    setLoading(true);
    try {
      const response = await herbApi.getAll(page, 12);
      const data = response.data.data;
      setHerbs(data.content || []);
      setTotalPages(data.totalPages || 0);
    } catch (error) {
      console.error("Failed to load herbs:", error);
    } finally {
      setLoading(false);
    }
  }, [page]);

  useEffect(() => {
    if (!debouncedSearch.trim()) {
      loadHerbs();
    }
  }, [page, loadHerbs]);

  // Tự động tìm kiếm khi debounced search thay đổi
  useEffect(() => {
    if (debouncedSearch.trim()) {
      performSearch(debouncedSearch);
    } else {
      loadHerbs();
    }
  }, [debouncedSearch]);

  const performSearch = async (keyword) => {
    setLoading(true);
    try {
      const response = await herbApi.search(keyword);
      setHerbs(response.data.data || []);
      setTotalPages(0);
    } catch (error) {
      console.error("Search failed:", error);
    } finally {
      setLoading(false);
    }
  };

  const handleSearch = async () => {
    if (!search.trim()) {
      loadHerbs();
      return;
    }
    performSearch(search);
  };

  return (
    <div className="min-h-screen bg-gray-50">
      {/* Header */}
      <header className="bg-white border-b border-gray-200 sticky top-0 z-10">
        <div className="max-w-6xl mx-auto px-4 py-4 flex items-center gap-4">
          <button
            onClick={() => navigate("/chat")}
            className="p-2 hover:bg-gray-100 rounded-lg transition-colors"
          >
            <FiArrowLeft className="text-xl" />
          </button>
          <FaLeaf className="text-primary-600 text-2xl" />
          <h1 className="text-xl font-bold text-gray-800">Tra cứu Dược Liệu</h1>
        </div>
      </header>

      <div className="max-w-6xl mx-auto px-4 py-6">
        {/* Search Bar */}
        <div className="flex gap-3 mb-8">
          <div className="flex-1 relative">
            <FiSearch className="absolute left-4 top-1/2 -translate-y-1/2 text-gray-400" />
            <input
              type="text"
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              onKeyDown={(e) => e.key === "Enter" && handleSearch()}
              placeholder="Tìm kiếm dược liệu..."
              className="w-full pl-11 pr-4 py-3 border border-gray-300 rounded-xl 
                         focus:outline-none focus:ring-2 focus:ring-primary-500 focus:border-transparent"
            />
          </div>
          <button
            onClick={handleSearch}
            className="px-6 py-3 bg-primary-600 text-white rounded-xl font-medium
                       hover:bg-primary-700 transition-colors"
          >
            Tìm kiếm
          </button>
        </div>

        {/* Herbs Grid */}
        {loading ? (
          <div className="flex justify-center py-12">
            <div className="animate-spin rounded-full h-12 w-12 border-t-2 border-b-2 border-primary-600"></div>
          </div>
        ) : herbs.length === 0 ? (
          <div className="text-center py-12 text-gray-500">
            Không tìm thấy dược liệu nào.
          </div>
        ) : (
          <>
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
              {herbs.map((herb) => (
                <HerbCard
                  key={herb.id}
                  herb={herb}
                  onClick={() => setSelectedHerb(herb)}
                />
              ))}
            </div>

            {/* Pagination */}
            {totalPages > 1 && (
              <div className="flex justify-center gap-2 mt-8">
                {Array.from({ length: totalPages }, (_, i) => (
                  <button
                    key={i}
                    onClick={() => setPage(i)}
                    className={`px-4 py-2 rounded-lg text-sm font-medium transition-colors
                               ${
                                 page === i
                                   ? "bg-primary-600 text-white"
                                   : "bg-white border border-gray-300 hover:bg-gray-50"
                               }`}
                  >
                    {i + 1}
                  </button>
                ))}
              </div>
            )}
          </>
        )}
      </div>

      {/* Herb Detail Modal */}
      {selectedHerb && (
        <div
          className="fixed inset-0 bg-black/50 z-50 flex items-center justify-center p-4"
          onClick={() => setSelectedHerb(null)}
        >
          <div
            className="bg-white rounded-2xl max-w-2xl w-full max-h-[85vh] overflow-y-auto"
            onClick={(e) => e.stopPropagation()}
          >
            {/* Modal Header */}
            <div className="sticky top-0 bg-white border-b border-gray-200 px-6 py-4 flex items-center justify-between rounded-t-2xl">
              <div className="flex items-center gap-3">
                <FaLeaf className="text-primary-600 text-xl" />
                <h2 className="text-xl font-bold text-gray-800">
                  {selectedHerb.name}
                </h2>
              </div>
              <button
                onClick={() => setSelectedHerb(null)}
                className="p-2 hover:bg-gray-100 rounded-lg"
              >
                <FiX className="text-xl" />
              </button>
            </div>

            {/* Modal Content */}
            <div className="px-6 py-4 space-y-4">
              {/* Herb Image */}
              {selectedHerb.imageUrl && (
                <div className="w-full h-56 rounded-lg overflow-hidden bg-gray-100">
                  <img
                    src={selectedHerb.imageUrl}
                    alt={selectedHerb.name}
                    className="w-full h-full object-cover"
                    onError={(e) => {
                      e.target.style.display = "none";
                    }}
                  />
                </div>
              )}

              {selectedHerb.scientificName && (
                <div>
                  <h3 className="text-sm font-semibold text-gray-500 uppercase">
                    Tên khoa học
                  </h3>
                  <p className="text-gray-800 italic">
                    {selectedHerb.scientificName}
                  </p>
                </div>
              )}
              {selectedHerb.family && (
                <div>
                  <h3 className="text-sm font-semibold text-gray-500 uppercase">
                    Họ thực vật
                  </h3>
                  <p className="text-gray-800">{selectedHerb.family}</p>
                </div>
              )}
              {selectedHerb.description && (
                <div>
                  <h3 className="text-sm font-semibold text-gray-500 uppercase">
                    Mô tả
                  </h3>
                  <p className="text-gray-800 leading-relaxed">
                    {selectedHerb.description}
                  </p>
                </div>
              )}
              {selectedHerb.usages && (
                <div>
                  <h3 className="text-sm font-semibold text-primary-700 uppercase">
                    Công dụng
                  </h3>
                  <p className="text-gray-800 leading-relaxed">
                    {selectedHerb.usages}
                  </p>
                </div>
              )}
              {selectedHerb.partsUsed && (
                <div>
                  <h3 className="text-sm font-semibold text-gray-500 uppercase">
                    Bộ phận dùng
                  </h3>
                  <p className="text-gray-800 leading-relaxed">
                    {selectedHerb.partsUsed}
                  </p>
                </div>
              )}
              {selectedHerb.distribution && (
                <div>
                  <h3 className="text-sm font-semibold text-gray-500 uppercase">
                    Vùng phân bố
                  </h3>
                  <p className="text-gray-800 leading-relaxed">
                    {selectedHerb.distribution}
                  </p>
                </div>
              )}
              {selectedHerb.preparation && (
                <div>
                  <h3 className="text-sm font-semibold text-gray-500 uppercase">
                    Cách dùng
                  </h3>
                  <p className="text-gray-800 leading-relaxed">
                    {selectedHerb.preparation}
                  </p>
                </div>
              )}
              {selectedHerb.sideEffects && (
                <div className="bg-red-50 rounded-lg p-4">
                  <h3 className="text-sm font-semibold text-red-700 uppercase">
                    ⚠️ Lưu ý & Tác dụng phụ
                  </h3>
                  <p className="text-red-800 leading-relaxed mt-1">
                    {selectedHerb.sideEffects}
                  </p>
                </div>
              )}
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
