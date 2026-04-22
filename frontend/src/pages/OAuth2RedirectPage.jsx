import { useEffect, useState } from "react";
import { useNavigate, useSearchParams } from "react-router-dom";
import { FaLeaf } from "react-icons/fa";
import { useAuth } from "../context/AuthContext";

/**
 * Trang xử lý callback sau khi đăng nhập OAuth2 (Google / GitHub) thành công.
 * Backend redirect về đây kèm token trong query params.
 */
export default function OAuth2RedirectPage() {
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();
  const { loginWithOAuth2 } = useAuth();
  const [error, setError] = useState("");

  useEffect(() => {
    const accessToken = searchParams.get("accessToken");
    const refreshToken = searchParams.get("refreshToken");
    const username = searchParams.get("username");
    const email = searchParams.get("email");
    const fullName = searchParams.get("fullName");
    const avatarUrl = searchParams.get("avatarUrl");
    const roles = searchParams.get("roles");
    const errorParam = searchParams.get("error");

    if (errorParam) {
      setError(decodeURIComponent(errorParam));
      setTimeout(() => navigate("/login"), 3000);
      return;
    }

    if (!accessToken || !username) {
      setError("Đăng nhập thất bại. Không nhận được token hợp lệ.");
      setTimeout(() => navigate("/login"), 3000);
      return;
    }

    // Lưu tokens và user info
    const userData = {
      username,
      email,
      fullName,
      avatarUrl: avatarUrl || null,
      roles: roles ? roles.split(",") : ["ROLE_USER"],
    };

    loginWithOAuth2(accessToken, refreshToken, userData);
    navigate("/chat", { replace: true });
  }, [searchParams, navigate, loginWithOAuth2]);

  if (error) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-gradient-to-br from-primary-50 to-green-100 px-4">
        <div className="text-center">
          <div className="w-16 h-16 rounded-full bg-red-100 flex items-center justify-center mx-auto mb-4">
            <FaLeaf className="text-red-400 text-3xl" />
          </div>
          <h2 className="text-xl font-semibold text-gray-800 mb-2">
            Đăng nhập thất bại
          </h2>
          <p className="text-gray-500 text-sm mb-4">{error}</p>
          <p className="text-gray-400 text-sm">
            Đang chuyển về trang đăng nhập...
          </p>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen flex items-center justify-center bg-gradient-to-br from-primary-50 to-green-100">
      <div className="text-center">
        <div className="inline-flex items-center justify-center w-16 h-16 rounded-full bg-primary-600 mb-4 animate-pulse">
          <FaLeaf className="text-white text-3xl" />
        </div>
        <h2 className="text-xl font-semibold text-gray-800 mb-2">
          Đang xử lý đăng nhập...
        </h2>
        <p className="text-gray-500 text-sm">Vui lòng chờ trong giây lát</p>
      </div>
    </div>
  );
}
