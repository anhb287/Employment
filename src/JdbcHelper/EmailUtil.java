/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package JdbcHelper;



import java.util.Properties;
import javax.mail.AuthenticationFailedException;
import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
/**
 *
 * @author PC
 */

public class EmailUtil {
    private static final String EMAIL_SENDER = "quocanhbuinhat@gmail.com"; 
    private static final String EMAIL_PASSWORD = "mkjjiljafkdbvmqg"; 
    

    public static void sendOTP(String recipientEmail, String otpCode) {
        // Cấu hình các thuộc tính cho Gmail SMTP
        Properties props = new Properties();
         props.put("mail.smtp.auth", "true");
         props.put("mail.smtp.starttls.enable", "true");
         props.put("mail.smtp.host", "smtp.gmail.com");
         props.put("mail.smtp.port", "587");
        // Tạo phiên làm việc có xác thực
        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(EMAIL_SENDER, EMAIL_PASSWORD);
            }
        });

        try {
            // Tạo nội dung email
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(EMAIL_SENDER));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
            message.setSubject("Mã OTP của bạn");
            message.setText("Mã OTP của bạn là: " + otpCode);

            // Gửi email
            Transport.send(message);
            System.out.println("Email đã được gửi thành công!");

        } catch (AuthenticationFailedException e) {
            System.out.println(" Lỗi xác thực Gmail: Sai email hoặc App Password.");
            System.out.println(" Bạn cần dùng App Password thay vì mật khẩu Gmail thường.");
            System.out.println(" Hướng dẫn: https://support.google.com/mail/?p=BadCredentials");
            e.printStackTrace();
        } catch (MessagingException e) {
            System.out.println("Lỗi gửi email: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

//karg emtu twky bchy