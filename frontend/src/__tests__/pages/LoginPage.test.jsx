import { render, screen, fireEvent, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, it, expect, vi, beforeEach } from "vitest";
import { MemoryRouter } from "react-router-dom";
import LoginPage from "../../pages/LoginPage";

// Mock useAuth
const mockLogin = vi.fn();
const mockNavigate = vi.fn();

vi.mock("../../context/AuthContext", () => ({
  useAuth: () => ({
    login: mockLogin,
    user: null,
  }),
}));

vi.mock("react-router-dom", async () => {
  const actual = await vi.importActual("react-router-dom");
  return {
    ...actual,
    useNavigate: () => mockNavigate,
  };
});

function renderLoginPage() {
  return render(
    <MemoryRouter>
      <LoginPage />
    </MemoryRouter>,
  );
}

describe("LoginPage", () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  it("hiển thị form đăng nhập", () => {
    renderLoginPage();
    expect(screen.getByText("Chatbot Dược Liệu")).toBeInTheDocument();
    expect(
      screen.getByPlaceholderText("Nhập tên đăng nhập"),
    ).toBeInTheDocument();
    expect(screen.getByPlaceholderText("Nhập mật khẩu")).toBeInTheDocument();
    expect(
      screen.getByRole("button", { name: "Đăng nhập" }),
    ).toBeInTheDocument();
  });

  it("hiển thị link đăng ký", () => {
    renderLoginPage();
    expect(screen.getByText("Đăng ký ngay")).toBeInTheDocument();
  });

  it("toggle hiển thị mật khẩu khi click nút show/hide", async () => {
    renderLoginPage();
    const passwordInput = screen.getByPlaceholderText("Nhập mật khẩu");

    // Mặc định là password (ẩn)
    expect(passwordInput).toHaveAttribute("type", "password");

    // Click toggle -> hiển thị
    const toggleBtn = passwordInput.parentElement.querySelector("button");
    fireEvent.click(toggleBtn);
    expect(passwordInput).toHaveAttribute("type", "text");

    // Click toggle lần nữa -> ẩn lại
    fireEvent.click(toggleBtn);
    expect(passwordInput).toHaveAttribute("type", "password");
  });

  it("gọi login và navigate khi submit thành công", async () => {
    mockLogin.mockResolvedValueOnce({ username: "test" });
    renderLoginPage();

    const usernameInput = screen.getByPlaceholderText("Nhập tên đăng nhập");
    const passwordInput = screen.getByPlaceholderText("Nhập mật khẩu");
    const submitBtn = screen.getByRole("button", { name: "Đăng nhập" });

    fireEvent.change(usernameInput, { target: { value: "testuser" } });
    fireEvent.change(passwordInput, { target: { value: "password123" } });
    fireEvent.click(submitBtn);

    await waitFor(() => {
      expect(mockLogin).toHaveBeenCalledWith({
        username: "testuser",
        password: "password123",
      });
      expect(mockNavigate).toHaveBeenCalledWith("/chat");
    });
  });

  it("hiển thị lỗi khi đăng nhập thất bại", async () => {
    mockLogin.mockRejectedValueOnce({
      response: { data: { message: "Sai tên đăng nhập hoặc mật khẩu" } },
    });
    renderLoginPage();

    fireEvent.change(screen.getByPlaceholderText("Nhập tên đăng nhập"), {
      target: { value: "wrong" },
    });
    fireEvent.change(screen.getByPlaceholderText("Nhập mật khẩu"), {
      target: { value: "wrong" },
    });
    fireEvent.click(screen.getByRole("button", { name: "Đăng nhập" }));

    await waitFor(() => {
      expect(
        screen.getByText("Sai tên đăng nhập hoặc mật khẩu"),
      ).toBeInTheDocument();
    });
  });

  it("hiển thị lỗi mặc định khi không có message từ server", async () => {
    mockLogin.mockRejectedValueOnce(new Error("Network Error"));
    renderLoginPage();

    fireEvent.change(screen.getByPlaceholderText("Nhập tên đăng nhập"), {
      target: { value: "user" },
    });
    fireEvent.change(screen.getByPlaceholderText("Nhập mật khẩu"), {
      target: { value: "pass" },
    });
    fireEvent.click(screen.getByRole("button", { name: "Đăng nhập" }));

    await waitFor(() => {
      expect(
        screen.getByText("Đăng nhập thất bại. Vui lòng thử lại."),
      ).toBeInTheDocument();
    });
  });
});
