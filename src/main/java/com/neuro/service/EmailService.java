package com.neuro.service;

import com.neuro.entity.User;
import com.neuro.repository.UserRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal=true)
public class EmailService {

    JavaMailSender mailSender;
    UserRepository userRepository;


    public void sendOtp(String email , String otp)
    {
        System.out.println("OTP va email" + email + otp);
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setSubject("Xác minh tài khoản ");
        message.setText("Mã OTP của bạn " + otp + " Sẽ hết hạn trong 5p");
        mailSender.send(message);
    }


    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public void sendMailToOne(String email, String subject, String content) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setTo(email);
        helper.setSubject(subject);
        helper.setText(createNotificationEmailTemplate(subject, content), true);

        mailSender.send(message);
    }

    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public void sendEmailToGroup(List<String> emails, String subject, String content) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        helper.setBcc(emails.toArray(new String[0]));
        helper.setSubject(subject);
        helper.setText(createNotificationEmailTemplate(subject, content), true);

        mailSender.send(message);
    }

    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public void sendEmailToAll(String subject, String content) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        List<String> emailList = userRepository.findAll()
                .stream()
                .filter(u -> !"ADMIN".equals(u.getRole()))
                .map(User::getEmail)
                .toList();

        if (emailList.isEmpty()) {
            throw new MessagingException("Không có user nào để gửi email.");
        }

        helper.setBcc(emailList.toArray(new String[0]));
        helper.setSubject(subject);
        helper.setText(createNotificationEmailTemplate(subject, content), true);

        mailSender.send(message);
    }


    private String createNotificationEmailTemplate(String subject, String content) {
        return "<!DOCTYPE html>" +
                "<html lang='vi'>" +
                "<head>" +
                "    <meta charset='UTF-8'>" +
                "    <meta name='viewport' content='width=device-width, initial-scale=1.0'>" +
                "</head>" +
                "<body style='margin: 0; padding: 0; font-family: -apple-system, BlinkMacSystemFont, \"Segoe UI\", Roboto, sans-serif; background-color: #f0f8ff;'>" +
                "    <table role='presentation' style='width: 100%; border-collapse: collapse;'>" +
                "        <tr>" +
                "            <td style='padding: 40px 20px;'>" +
                "                <table role='presentation' style='max-width: 600px; width: 100%; margin: 0 auto; background-color: #ffffff; border-radius: 16px; box-shadow: 0 8px 30px rgba(0,128,128,0.15); overflow: hidden;'>" +
                "                    " +
                "                    <!-- Header -->" +
                "                    <tr>" +
                "                        <td style='background: linear-gradient(135deg, #0a7d7d 0%, #0eb5b5 100%); padding: 35px 30px; text-align: center;'>" +
                "                            <div style='background-color: #ffffff; width: 80px; height: 80px; margin: 0 auto 15px; border-radius: 50%; display: inline-flex; align-items: center; justify-content: center; box-shadow: 0 4px 15px rgba(0,0,0,0.1);'>" +
                "                                <span style='font-size: 40px; line-height: 1;'>🏥</span>" +
                "                            </div>" +
                "                            <h1 style='margin: 0; color: #ffffff; font-size: 26px; font-weight: 700; letter-spacing: -0.5px;'>Neuro Việt Nam</h1>" +
                "                            <p style='margin: 8px 0 0; color: rgba(255,255,255,0.9); font-size: 14px; font-weight: 400;'>Sức khỏe - Chất lượng - Uy tín</p>" +
                "                        </td>" +
                "                    </tr>" +
                "                    " +
                "                    <!-- Content -->" +
                "                    <tr>" +
                "                        <td style='padding: 45px 35px;'>" +
                "                            <h2 style='margin: 0 0 25px; color: #0a7d7d; font-size: 22px; font-weight: 600; text-align: center; line-height: 1.3;'>" +
                "                                " + escapeHtml(subject) +
                "                            </h2>" +
                "                            " +
                "                            <!-- Main Message Box -->" +
                "                            <table role='presentation' style='width: 100%; margin: 30px 0;'>" +
                "                                <tr>" +
                "                                    <td style='background: linear-gradient(135deg, #f8fdff 0%, #e8f5f5 100%); border-left: 4px solid #0a7d7d; padding: 25px; border-radius: 10px;'>" +
                "                                        <p style='margin: 0; color: #333333; font-size: 15px; line-height: 1.8; white-space: pre-line;'>" +
                "                                            " + escapeHtml(content) +
                "                                        </p>" +
                "                                    </td>" +
                "                                </tr>" +
                "                            </table>" +
                "                            " +
                "                            <!-- Action Button (Optional) -->" +
                "                            <table role='presentation' style='width: 100%; margin: 35px 0;'>" +
                "                                <tr>" +
                "                                    <td style='text-align: center;'>" +
                "                                        <a href='https://amethyt.vn' style='display: inline-block; background: linear-gradient(135deg, #0a7d7d 0%, #0eb5b5 100%); color: #ffffff; text-decoration: none; padding: 14px 40px; border-radius: 10px; font-size: 15px; font-weight: 600; box-shadow: 0 4px 15px rgba(10,125,125,0.3);'>Truy Cập Website</a>" +
                "                                    </td>" +
                "                                </tr>" +
                "                            </table>" +
                "                            " +
                "                            <p style='margin: 25px 0 0; color: #666666; font-size: 14px; line-height: 1.6; text-align: center;'>" +
                "                                Nếu có bất kỳ thắc mắc nào, vui lòng liên hệ với chúng tôi qua hotline hoặc email hỗ trợ." +
                "                            </p>" +
                "                        </td>" +
                "                    </tr>" +
                "                    " +
                "                    <!-- Info Section -->" +
                "                    <tr>" +
                "                        <td style='background: linear-gradient(135deg, #e8f5f5 0%, #d4eded 100%); padding: 30px 35px;'>" +
                "                            <table role='presentation' style='width: 100%;'>" +
                "                                <tr>" +
                "                                    <td style='text-align: center; padding-bottom: 15px;'>" +
                "                                        <span style='font-size: 28px;'>💊</span>" +
                "                                        <h3 style='margin: 10px 0 15px; color: #0a7d7d; font-size: 17px; font-weight: 600;'>Cam Kết Của Chúng Tôi</h3>" +
                "                                    </td>" +
                "                                </tr>" +
                "                            </table>" +
                "                            <table role='presentation' style='width: 100%;'>" +
                "                                <tr>" +
                "                                    <td style='padding: 6px 0;'>" +
                "                                        <table role='presentation' style='width: 100%;'>" +
                "                                            <tr>" +
                "                                                <td style='width: 25px; vertical-align: top; padding-top: 2px;'>" +
                "                                                    <span style='color: #0a7d7d; font-size: 16px;'>✓</span>" +
                "                                                </td>" +
                "                                                <td>" +
                "                                                    <p style='margin: 0; color: #555555; font-size: 13px;'>" +
                "                                                        Sản phẩm chính hãng 100%, có đầy đủ giấy tờ chứng nhận" +
                "                                                    </p>" +
                "                                                </td>" +
                "                                            </tr>" +
                "                                        </table>" +
                "                                    </td>" +
                "                                </tr>" +
                "                                <tr>" +
                "                                    <td style='padding: 6px 0;'>" +
                "                                        <table role='presentation' style='width: 100%;'>" +
                "                                            <tr>" +
                "                                                <td style='width: 25px; vertical-align: top; padding-top: 2px;'>" +
                "                                                    <span style='color: #0a7d7d; font-size: 16px;'>✓</span>" +
                "                                                </td>" +
                "                                                <td>" +
                "                                                    <p style='margin: 0; color: #555555; font-size: 13px;'>" +
                "                                                        Giao hàng nhanh chóng, đóng gói cẩn thận" +
                "                                                    </p>" +
                "                                                </td>" +
                "                                            </tr>" +
                "                                        </table>" +
                "                                    </td>" +
                "                                </tr>" +
                "                                <tr>" +
                "                                    <td style='padding: 6px 0;'>" +
                "                                        <table role='presentation' style='width: 100%;'>" +
                "                                            <tr>" +
                "                                                <td style='width: 25px; vertical-align: top; padding-top: 2px;'>" +
                "                                                    <span style='color: #0a7d7d; font-size: 16px;'>✓</span>" +
                "                                                </td>" +
                "                                                <td>" +
                "                                                    <p style='margin: 0; color: #555555; font-size: 13px;'>" +
                "                                                        Hỗ trợ tư vấn 24/7, đổi trả dễ dàng" +
                "                                                    </p>" +
                "                                                </td>" +
                "                                            </tr>" +
                "                                        </table>" +
                "                                    </td>" +
                "                                </tr>" +
                "                            </table>" +
                "                        </td>" +
                "                    </tr>" +
                "                    " +
                "                    <!-- Footer -->" +
                "                    <tr>" +
                "                        <td style='padding: 35px 35px 30px; text-align: center; background-color: #ffffff; border-top: 1px solid #e0e0e0;'>" +
                "                            <p style='margin: 0 0 15px; color: #0a7d7d; font-size: 14px; font-weight: 600;'>" +
                "                                📞 Hotline: 1900-xxxx | 📧 support@medicare.vn" +
                "                            </p>" +
                "                            <p style='margin: 0 0 8px; color: #888888; font-size: 12px;'>" +
                "                                © 2025 Neuro Việt Nam - Thiết bị y tế & Sức khỏe" +
                "                            </p>" +
                "                            <p style='margin: 0; color: #999999; font-size: 11px;'>" +
                "                                Email được gửi tự động, vui lòng không trả lời email này." +
                "                            </p>" +
                "                            <div style='margin-top: 20px;'>" +
                "                                <a href='#' style='color: #0a7d7d; text-decoration: none; font-size: 12px; margin: 0 8px;'>Chính sách bảo mật</a>" +
                "                                <span style='color: #cccccc;'>|</span>" +
                "                                <a href='#' style='color: #0a7d7d; text-decoration: none; font-size: 12px; margin: 0 8px;'>Điều khoản sử dụng</a>" +
                "                            </div>" +
                "                        </td>" +
                "                    </tr>" +
                "                    " +
                "                </table>" +
                "            </td>" +
                "        </tr>" +
                "    </table>" +
                "</body>" +
                "</html>";
    }

    // Helper method để escape HTML characters
    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
