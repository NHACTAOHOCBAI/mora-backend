package com.mora.backend.service;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import com.mora.backend.exception.*;
import java.net.URI;

@Service
@RequiredArgsConstructor
@Slf4j
public class PasswordRecoveryMail {
    private final JavaMailSender sender;
    @Value("${password-recovery.enabled:false}") private boolean enabled;
    @Value("${password-recovery.frontend-url:http://localhost:5173}") private String frontendUrl;
    @Value("${password-recovery.from:}") private String from;

    @PostConstruct
    void validate() {
        if (!enabled) return;
        URI uri = URI.create(frontendUrl);
        if (uri.getHost() == null || !("https".equals(uri.getScheme()) || "http".equals(uri.getScheme()))
                || uri.getRawQuery() != null || uri.getRawFragment() != null || uri.getUserInfo() != null
                || from.isBlank()) {
            throw new IllegalStateException("Configure PASSWORD_RECOVERY_FRONTEND_URL and MAIL_FROM");
        }
    }

    public void requireAvailable() {
        if (!enabled) throw new AppException(ErrorCode.RECOVERY_UNAVAILABLE);
    }

    public void verifyEmail(String email, String token) {
        requireAvailable();
        var message = new org.springframework.mail.SimpleMailMessage();
        message.setFrom(from);
        message.setTo(email);
        message.setSubject("Mora · Xác thực email");
        message.setText("""
            Mở liên kết bên dưới rồi chọn Xác thực email để xác nhận địa chỉ của bạn.

            %s/verify-email#token=%s

            Liên kết chỉ dùng một lần trong 30 phút. Nếu bạn không yêu cầu, hãy bỏ qua thư này.
            """.formatted(frontendUrl.replaceAll("/+$", ""), token));
        try { sender.send(message); }
        catch (org.springframework.mail.MailException error) {
            throw new AppException(ErrorCode.RECOVERY_UNAVAILABLE);
        }
    }

    @Async("passwordRecoveryExecutor")
    public void send(String email, String token) {
        String link = frontendUrl.replaceAll("/+$", "") + "/reset-password?token=" + token;
        try {
            var message = sender.createMimeMessage();
            var helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(from, "Mora");
            helper.setTo(email);
            helper.setSubject("Đặt lại mật khẩu tài khoản Mora");
            String plain = """
                    Đặt lại mật khẩu

                    Mora đã nhận được yêu cầu đặt lại mật khẩu cho tài khoản của bạn.
                    Mở liên kết bên dưới để tạo mật khẩu mới.

                    Đặt lại mật khẩu: %s

                    Liên kết có hiệu lực trong 30 phút và chỉ dùng được một lần.
                    Nếu bạn không gửi yêu cầu này, bạn có thể bỏ qua email. Mật khẩu hiện tại của bạn vẫn được giữ nguyên.
                    """.formatted(link);
            String html = """
                    <!doctype html>
                    <html lang="vi"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1"></head>
                    <body style="margin:0;background:#f5f5f5;color:#171717;font-family:Arial,Helvetica,sans-serif">
                    <div style="display:none;max-height:0;overflow:hidden;mso-hide:all">Liên kết đặt lại mật khẩu có hiệu lực trong 30 phút.</div>
                    <table role="presentation" width="100%" cellpadding="0" cellspacing="0" style="background:#f5f5f5">
                    <tr><td align="center" style="padding:28px 12px">
                    <table role="presentation" width="100%" cellpadding="0" cellspacing="0" style="max-width:560px;table-layout:fixed;background:#ffffff;border:1px solid #dedede;border-radius:16px">
                    <tr><td align="left" style="padding:28px 24px;font-size:16px;line-height:1.55">
                      <table role="presentation" cellpadding="0" cellspacing="0"><tr>
                        <td style="padding:0 8px 24px 0"><img src="cid:mora-logo" alt="" width="32" height="32" style="display:block;border:0"></td>
                        <td valign="middle" style="padding-bottom:24px;font-size:18px;font-weight:bold">Mora</td>
                      </tr></table>
                      <h1 style="margin:0 0 12px;font-size:26px;line-height:1.2">Đặt lại mật khẩu</h1>
                      <p style="margin:0 0 22px">Mora đã nhận được yêu cầu đặt lại mật khẩu cho tài khoản của bạn. Chọn nút bên dưới để tạo mật khẩu mới.</p>
                      <a href="{resetLink}" style="display:inline-block;padding:12px 20px;background:#171717;color:#ffffff;border-radius:8px;font-weight:bold;line-height:22px;text-decoration:none">Đặt lại mật khẩu</a>
                      <p style="margin:12px 0 24px;color:#525252;font-size:14px">Liên kết có hiệu lực trong 30 phút và chỉ dùng được một lần.</p>
                      <p style="margin:0;padding-top:20px;border-top:1px solid #dedede;color:#525252;font-size:14px">Nếu bạn không gửi yêu cầu này, bạn có thể bỏ qua email. Mật khẩu hiện tại của bạn vẫn được giữ nguyên.</p>
                      <p style="margin:16px 0 4px;color:#525252;font-size:14px">Nếu nút không hoạt động, hãy sao chép liên kết sau vào trình duyệt của bạn.</p>
                      <a href="{resetLink}" style="color:#525252;font-size:13px;word-break:break-all;overflow-wrap:anywhere">{resetLink}</a>
                    </td></tr></table></td></tr></table></body></html>
                    """.replace("{resetLink}", org.springframework.web.util.HtmlUtils.htmlEscape(link, "UTF-8"));
            helper.setText(plain, html);
            helper.addInline("mora-logo", new ClassPathResource("mail/frog-logo.png"), "image/png");
            sender.send(message);
        } catch (org.springframework.mail.MailException | jakarta.mail.MessagingException | java.io.UnsupportedEncodingException error) {
            // Never log recipient, raw token, message body or SMTP credentials.
            log.error("Password recovery email delivery failed ({})", error.getClass().getSimpleName());
        }
    }
}
