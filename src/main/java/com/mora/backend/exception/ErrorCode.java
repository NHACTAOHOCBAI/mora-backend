package com.mora.backend.exception;

import org.springframework.http.HttpStatus;
import lombok.Getter;

@Getter
public enum ErrorCode {
    CHAT_REQUEST_CONFLICT(1047, "Request ID đã được dùng với nội dung khác", HttpStatus.CONFLICT),
    CHAT_REQUEST_PROCESSING(1048, "Lượt hỏi đang được xử lý", HttpStatus.CONFLICT),
    MESSAGE_NOT_FOUND(1035, "Không tìm thấy tin nhắn trong không gian này", HttpStatus.NOT_FOUND),
    PASSWORD_REUSED(1080, "Mật khẩu mới phải khác mật khẩu hiện tại.", HttpStatus.BAD_REQUEST),
    GOOGLE_ACCOUNT_REQUIRED(1083, "Hãy dùng nút Đăng nhập bằng Google cho tài khoản này.", HttpStatus.BAD_REQUEST),
    GOOGLE_EMAIL_IN_USE(1084, "Email này đã được dùng trên Mora. Hãy đăng nhập bằng phương thức đã dùng khi đăng ký.", HttpStatus.CONFLICT),
    GOOGLE_CREDENTIAL_INVALID(1085, "Không thể xác thực tài khoản Google. Vui lòng thử lại.", HttpStatus.UNAUTHORIZED),
    GOOGLE_SIGN_IN_UNAVAILABLE(1086, "Đăng nhập Google tạm thời chưa sẵn sàng.", HttpStatus.SERVICE_UNAVAILABLE),
    EMAIL_NOT_VERIFIED(1087, "Vui lòng xác nhận email trước khi đăng nhập.", HttpStatus.FORBIDDEN),
    EMAIL_LINK_INVALID(1081, "Liên kết xác thực không hợp lệ, đã hết hạn hoặc đã được dùng.", HttpStatus.BAD_REQUEST),
    AVATAR_INVALID(1082, "Chọn ảnh JPG, PNG hoặc WebP hợp lệ, tối đa 16 triệu điểm ảnh.", HttpStatus.BAD_REQUEST),
    RESET_LINK_INVALID(1040, "Liên kết khôi phục không hợp lệ, đã hết hạn hoặc đã được sử dụng. Vui lòng yêu cầu liên kết mới.", HttpStatus.BAD_REQUEST),
    RECOVERY_RATE_LIMITED(1041, "Bạn đã yêu cầu quá nhanh. Vui lòng chờ ít nhất 60 giây hoặc thử lại sau.", HttpStatus.TOO_MANY_REQUESTS),
    RECOVERY_UNAVAILABLE(1042, "Dịch vụ gửi email chưa sẵn sàng. Vui lòng thử lại sau.", HttpStatus.SERVICE_UNAVAILABLE),
    RESET_PASSWORD_INVALID(1043, "Mật khẩu phải có ít nhất 6 ký tự và không vượt quá 72 byte UTF-8.", HttpStatus.BAD_REQUEST),
    UNCATEGORIZED_EXCEPTION(9999, "Lỗi không xác định", HttpStatus.INTERNAL_SERVER_ERROR),
    INVALID_KEY(1001, "Dữ liệu yêu cầu không hợp lệ", HttpStatus.BAD_REQUEST),
    USER_EXISTED(1002, "Người dùng đã tồn tại", HttpStatus.BAD_REQUEST),
    INVALID_PASSWORD(1004, "Mật khẩu không hợp lệ", HttpStatus.BAD_REQUEST),
    USER_NOT_FOUND(1005, "Không tìm thấy người dùng", HttpStatus.NOT_FOUND),
    UNAUTHENTICATED(1006, "Không thể xác thực danh tính", HttpStatus.UNAUTHORIZED),
    UNAUTHORIZED(1007, "Bạn không có quyền truy cập chức năng này", HttpStatus.FORBIDDEN),
    DOCUMENT_RETRY_UNAVAILABLE(1049, "Chỉ có thể xử lý lại PDF bị lỗi khi tệp gốc còn trong hệ thống.", HttpStatus.CONFLICT),
    CONTENT_PROCESSING(1060, "Tài liệu đang được xử lý. Vui lòng chờ xử lý xong rồi chuyển vào thùng rác.", HttpStatus.CONFLICT),
    DOCUMENT_RETRY_BUSY(1051, "Hệ thống đang bận. Vui lòng thử xử lý lại PDF sau.", HttpStatus.SERVICE_UNAVAILABLE),
    DOCUMENT_PROCESSING(1050, "Tài liệu đang được xử lý. Vui lòng đợi.", HttpStatus.CONFLICT),
    DOCUMENT_NOT_FOUND(1008, "Không tìm thấy tài liệu", HttpStatus.NOT_FOUND),
    FILE_UPLOAD_FAILED(1009, "Tải file lên hệ thống thất bại", HttpStatus.INTERNAL_SERVER_ERROR),
    INVALID_FILE_FORMAT(1010, "Định dạng tệp không hợp lệ, chỉ hỗ trợ PDF", HttpStatus.BAD_REQUEST),
    SPACE_NOT_FOUND(1011, "Không tìm thấy Không gian học tập", HttpStatus.NOT_FOUND),
    PDF_PROCESSING_FAILED(1012, "Lỗi bóc tách hoặc xử lý tài liệu PDF", HttpStatus.INTERNAL_SERVER_ERROR),
    AI_ENGINE_ERROR(1013, "Dịch vụ AI đang gặp sự cố. Vui lòng thử lại sau.", HttpStatus.INTERNAL_SERVER_ERROR),
    AI_CONFIGURATION_REQUIRED(1017, "Dịch vụ AI chưa được cấu hình. Vui lòng liên hệ quản trị viên.", HttpStatus.SERVICE_UNAVAILABLE),
    IMAGE_RESOURCES_NOT_FOUND(1014, "Không tìm thấy tài nguyên hình ảnh trong tài liệu", HttpStatus.NOT_FOUND),
    IMAGE_EXTRACTION_FAILED(1015, "Lỗi trích xuất hình ảnh từ tài liệu", HttpStatus.INTERNAL_SERVER_ERROR),
    OLD_PASSWORD_INCORRECT(1018, "Mật khẩu cũ không chính xác", HttpStatus.BAD_REQUEST),
    FILE_TOO_LARGE(1019, "Kích thước ảnh đại diện không được vượt quá 5MB", HttpStatus.BAD_REQUEST),
    SPACE_MEMBER_NOT_FOUND(1021, "Không tìm thấy thành viên trong Không gian học tập", HttpStatus.NOT_FOUND),
    SPACE_MEMBER_ALREADY_EXISTS(1022, "Người dùng đã là thành viên của Không gian học tập", HttpStatus.BAD_REQUEST),
    INVITATION_NOT_FOUND(1023, "Mã mời không tồn tại hoặc đã hết hiệu lực", HttpStatus.NOT_FOUND),
    INVITATION_EXPIRED(1024, "Mã mời đã hết hạn", HttpStatus.BAD_REQUEST),
    CANNOT_REMOVE_OWNER(1025, "Không thể xóa chủ sở hữu Không gian học tập", HttpStatus.BAD_REQUEST),
    SPACE_ACCESS_DENIED(1026, "Bạn không có quyền thực hiện hành động này trong Không gian học tập", HttpStatus.FORBIDDEN),
    DOCUMENT_TOO_LARGE(1027, "Kích thước tài liệu không được vượt quá 15MB", HttpStatus.PAYLOAD_TOO_LARGE),
    MALFORMED_REQUEST(1028, "Dữ liệu gửi lên không đúng định dạng", HttpStatus.BAD_REQUEST),
    MISSING_REQUEST_DATA(1029, "Thiếu thông tin bắt buộc", HttpStatus.BAD_REQUEST),
    ACCOUNT_LOCKED(1061, "Tài khoản của bạn đã bị khóa bởi quản trị viên. Vui lòng liên hệ bộ phận hỗ trợ để được giải quyết.", HttpStatus.FORBIDDEN),
    SELF_LOCK(1062, "Bạn không thể tự khóa tài khoản của mình.", HttpStatus.BAD_REQUEST),
    INVALID_REQUEST_PARAMETER(1030, "Tham số yêu cầu không hợp lệ", HttpStatus.BAD_REQUEST),
    UPGRADE_CONFLICT(1055, "Yêu cầu không còn hợp lệ hoặc tài khoản đã có thay đổi gói đang chờ.", HttpStatus.CONFLICT),
    UPGRADE_NOT_FOUND(1056, "Không tìm thấy yêu cầu nâng gói.", HttpStatus.NOT_FOUND),
    SPACE_DOCUMENT_LIMIT_REACHED(1054, "Không gian đã đạt giới hạn tài liệu.", HttpStatus.CONFLICT),
    SPACE_QUOTA_EXCEEDED(1044, "Gói hiện tại đã đạt giới hạn số Space. Vui lòng nâng cấp gói.", HttpStatus.CONFLICT),
    AI_TOKEN_QUOTA_EXCEEDED(1045, "Gói hiện tại đã dùng hết quota token AI. Vui lòng nâng cấp gói hoặc chờ chu kỳ mới.", HttpStatus.TOO_MANY_REQUESTS),
    PLAN_DOWNGRADE_BLOCKED(1046, "Bạn đang sở hữu nhiều Space hơn giới hạn của gói muốn hạ.", HttpStatus.CONFLICT),
    SPACE_NOTE_NOT_FOUND(1052, "Không tìm thấy ghi chú", HttpStatus.NOT_FOUND),
    SPACE_NOTE_UPDATE_CONFLICT(1053, "Mã cập nhật ghi chú đã được sử dụng", HttpStatus.CONFLICT)
    ;

    private final int code;
    private final String message;
    private final HttpStatus statusCode;

    ErrorCode(int code, String message, HttpStatus statusCode) {
        this.code = code;
        this.message = message;
        this.statusCode = statusCode;
    }
}
