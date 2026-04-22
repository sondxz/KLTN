import { render, screen, fireEvent, waitFor } from "@testing-library/react";
import { describe, it, expect, vi, beforeEach } from "vitest";
import { AuthProvider, useAuth } from "../../context/AuthContext";
import authApi from "../../api/authApi";

// Mock authApi
vi.mock("../../api/authApi", () => ({
  default: {
    login: vi.fn(),
    register: vi.fn(),
    logout: vi.fn(),
  },
}));

// Test component that uses the context
function TestConsumer() {
  const { user, isAuthenticated, isAdmin, login, logout } = useAuth();
  return (
    <div>
      <span data-testid="auth-status">
        {isAuthenticated ? "authenticated" : "not-authenticated"}
      </span>
      <span data-testid="admin-status">{isAdmin ? "admin" : "user"}</span>
      <span data-testid="username">{user?.username || "none"}</span>
      <button
        data-testid="login-btn"
        onClick={() => login({ username: "test", password: "123" })}
      >
        Login
      </button>
      <button data-testid="logout-btn" onClick={logout}>
        Logout
      </button>
    </div>
  );
}

describe("AuthContext", () => {
  beforeEach(() => {
    vi.clearAllMocks();
    localStorage.clear();
  });

  it("ban đầu chưa đăng nhập", () => {
    render(
      <AuthProvider>
        <TestConsumer />
      </AuthProvider>,
    );
    expect(screen.getByTestId("auth-status")).toHaveTextContent(
      "not-authenticated",
    );
    expect(screen.getByTestId("username")).toHaveTextContent("none");
  });

  it("khôi phục user từ localStorage", () => {
    localStorage.setItem("accessToken", "test-token");
    localStorage.setItem(
      "user",
      JSON.stringify({ username: "saved", roles: ["ROLE_USER"] }),
    );

    render(
      <AuthProvider>
        <TestConsumer />
      </AuthProvider>,
    );

    expect(screen.getByTestId("auth-status")).toHaveTextContent(
      "authenticated",
    );
    expect(screen.getByTestId("username")).toHaveTextContent("saved");
  });

  it("đăng nhập thành công cập nhật user", async () => {
    authApi.login.mockResolvedValueOnce({
      data: {
        data: {
          accessToken: "new-token",
          refreshToken: "refresh-token",
          username: "testuser",
          email: "test@email.com",
          fullName: "Test User",
          roles: ["ROLE_USER"],
        },
      },
    });

    render(
      <AuthProvider>
        <TestConsumer />
      </AuthProvider>,
    );

    fireEvent.click(screen.getByTestId("login-btn"));

    await waitFor(() => {
      expect(screen.getByTestId("auth-status")).toHaveTextContent(
        "authenticated",
      );
      expect(screen.getByTestId("username")).toHaveTextContent("testuser");
    });

    expect(localStorage.getItem("accessToken")).toBe("new-token");
  });

  it("đăng xuất xóa user và token", async () => {
    localStorage.setItem("accessToken", "test-token");
    localStorage.setItem("refreshToken", "refresh-token");
    localStorage.setItem(
      "user",
      JSON.stringify({ username: "user1", roles: [] }),
    );
    authApi.logout.mockResolvedValueOnce({});

    render(
      <AuthProvider>
        <TestConsumer />
      </AuthProvider>,
    );

    expect(screen.getByTestId("auth-status")).toHaveTextContent(
      "authenticated",
    );

    fireEvent.click(screen.getByTestId("logout-btn"));

    await waitFor(() => {
      expect(screen.getByTestId("auth-status")).toHaveTextContent(
        "not-authenticated",
      );
    });

    expect(localStorage.getItem("accessToken")).toBeNull();
  });

  it("nhận diện admin role", () => {
    localStorage.setItem("accessToken", "token");
    localStorage.setItem(
      "user",
      JSON.stringify({ username: "admin", roles: ["ROLE_ADMIN"] }),
    );

    render(
      <AuthProvider>
        <TestConsumer />
      </AuthProvider>,
    );

    expect(screen.getByTestId("admin-status")).toHaveTextContent("admin");
  });

  it("useAuth throw error khi dùng ngoài Provider", () => {
    // Suppress console.error for expected error
    const spy = vi.spyOn(console, "error").mockImplementation(() => {});
    expect(() => render(<TestConsumer />)).toThrow(
      "useAuth must be used within AuthProvider",
    );
    spy.mockRestore();
  });
});
