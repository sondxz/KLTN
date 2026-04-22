import { useState } from "react";
import { FaLeaf } from "react-icons/fa";

export default function HerbCard({ herb, onClick }) {
  const [imgError, setImgError] = useState(false);

  return (
    <div
      onClick={onClick}
      className="bg-white rounded-xl border border-gray-200 overflow-hidden hover:shadow-lg 
                 hover:border-primary-300 transition-all duration-300 cursor-pointer group"
    >
      {/* Thumbnail Image */}
      {herb.imageUrl && !imgError ? (
        <div className="w-full h-40 overflow-hidden bg-gray-100">
          <img
            src={herb.imageUrl}
            alt={herb.name}
            className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-300"
            onError={() => setImgError(true)}
            loading="lazy"
          />
        </div>
      ) : (
        <div className="w-full h-32 bg-gradient-to-br from-primary-50 to-green-50 flex items-center justify-center">
          <FaLeaf className="text-primary-300 text-4xl" />
        </div>
      )}

      <div className="p-4">
        <div className="flex items-start gap-3">
          <div className="flex-1 min-w-0">
            <h3 className="font-semibold text-lg text-gray-800 group-hover:text-primary-700 transition-colors">
              {herb.name}
            </h3>
            {herb.scientificName && (
              <p className="text-sm text-gray-500 italic mb-2">
                {herb.scientificName}
              </p>
            )}
            {herb.family && (
              <span className="inline-block text-xs bg-primary-50 text-primary-700 px-2 py-0.5 rounded-full mb-2">
                {herb.family}
              </span>
            )}
            <p className="text-sm text-gray-600 line-clamp-2 mt-1">
              {herb.description}
            </p>
          </div>
        </div>
      </div>
    </div>
  );
}
