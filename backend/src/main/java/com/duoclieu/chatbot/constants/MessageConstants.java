package com.duoclieu.chatbot.constants;

/**
 * Hằng số thông báo tiếng Việt dùng chung trong hệ thống.
 */
public final class MessageConstants {

    private MessageConstants() {
    }

    // === Auth Messages ===
    public static final String LOGIN_SUCCESS = "Đăng nhập thành công";
    public static final String REGISTER_SUCCESS = "Đăng ký thành công";
    public static final String LOGOUT_SUCCESS = "Đăng xuất thành công";
    public static final String TOKEN_REFRESHED = "Token đã được làm mới";
    public static final String USERNAME_EXISTS = "Tên đăng nhập đã tồn tại";
    public static final String EMAIL_EXISTS = "Email đã được sử dụng";
    public static final String USER_NOT_FOUND = "Người dùng không tồn tại";
    public static final String INVALID_CREDENTIALS = "Tên đăng nhập hoặc mật khẩu không đúng";
    public static final String INVALID_REFRESH_TOKEN = "Refresh token không hợp lệ";
    public static final String EXPIRED_REFRESH_TOKEN = "Refresh token đã hết hạn. Vui lòng đăng nhập lại.";
    public static final String ACCESS_DENIED = "Bạn không có quyền truy cập";

    // === Herb Messages ===
    public static final String HERB_CREATED = "Thêm dược liệu thành công";
    public static final String HERB_UPDATED = "Cập nhật dược liệu thành công";
    public static final String HERB_DELETED = "Xóa dược liệu thành công";

    // === Chat Messages ===
    public static final String SESSION_DELETED = "Đã xóa session";
    public static final String CONVERSATION_DELETED = "Đã xóa cuộc hội thoại";
    public static final String CHAT_ERROR = "Xin lỗi, tôi gặp sự cố khi xử lý câu hỏi của bạn. Vui lòng thử lại sau.";

    public static final String AI_UNAVAILABLE = "Xin lỗi, tôi không thể xử lý câu hỏi của bạn lúc này. Vui lòng thử lại sau.";
    public static final String NO_CONTEXT_FOUND = "Không tìm thấy thông tin liên quan trong cơ sở dữ liệu dược liệu.";

    // === General Messages ===
    public static final String SUCCESS = "Thành công";
    public static final String VALIDATION_ERROR = "Dữ liệu không hợp lệ";
    public static final String SYSTEM_ERROR = "Đã xảy ra lỗi hệ thống. Vui lòng thử lại sau.";
}
