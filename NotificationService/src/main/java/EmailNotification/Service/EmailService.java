package EmailNotification.Service;

import EmailNotification.Entity.OtpEntity;
import EmailNotification.Repository.OtpRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.Random;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender javaMailSender;

    @Autowired
    private OtpRepository otpRepository;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd MMMM yyyy, hh:mm a");

    @Async
    public void SendEmail(String email, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(email);
            message.setSubject(subject);
            message.setText(body);
            javaMailSender.send(message);
        } catch (Exception e) {
            System.err.println("Error sending email: " + e.getMessage());
        }
    }

    @Async
    public void sendPaymentSuccessEmail(
            String email,
            String paymentId,
            double amount) {

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(email);
            message.setSubject("Payment Receipt | NovaKart");

            String formattedDate = LocalDateTime.now().format(DATE_FORMATTER);
            String formattedAmount = String.format("%,.2f", amount);

            message.setText(
                    "Hello Valued Customer,\n\n" +
                    "Thank you for your purchase! We have successfully received your payment.\n\n" +
                    "Payment Receipt:\n" +
                    "• Payment Transaction ID: " + paymentId + "\n" +
                    "• Amount Paid: ₹" + formattedAmount + "\n" +
                    "• Payment Method: Online (Razorpay Secured)\n" +
                    "• Date & Time: " + formattedDate + " (IST)\n" +
                    "• Status: Completed & Confirmed\n\n" +
                    "Order Status & Delivery:\n" +
                    "Your items are currently being packed and prepared for dispatch. You will receive a tracking update once your package is handed over to our courier partner.\n\n" +
                    "You can view your invoice and track live delivery anytime under 'My Orders' at www.novakart.com.\n\n" +
                    "If you have any questions regarding this transaction, please contact our support team at support@novakart.com.\n\n" +
                    "Regards,\n" +
                    "NovaKart Billing & Payments Team\n" +
                    "www.novakart.com\n"
            );
            javaMailSender.send(message);
        } catch (Exception e) {
            System.err.println("Error sending payment success email: " + e.getMessage());
        }
    }

    public void sendOtp(String email) {
        int generatedOtp = 100000 + new Random().nextInt(900000);

        OtpEntity otpEntity = new OtpEntity();
        otpEntity.setEmail(email);
        otpEntity.setOtp(generatedOtp);
        otpEntity.setCreatedAt(LocalDateTime.now());
        otpEntity.setExpiryTime(LocalDateTime.now().plusMinutes(5));
        otpEntity.setVerified(false);
        otpRepository.save(otpEntity);

        sendOtpEmailAsync(email, generatedOtp);
    }

    @Async
    public void sendOtpEmailAsync(String email, int generatedOtp) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(email);
            message.setSubject("Your NovaKart One-Time Password (OTP): " + generatedOtp);

            message.setText(
                    "Hello,\n\n" +
                    "Your One-Time Password (OTP) for NovaKart account verification is:\n\n" +
                    generatedOtp + "\n\n" +
                    "This OTP is valid for 5 minutes.\n\n" +
                    "For security reasons, please do not share this code with anyone. NovaKart staff will never ask for your password or OTP.\n\n" +
                    "If you did not request this verification code, please ignore this email.\n\n" +
                    "Regards,\n" +
                    "NovaKart Security Team\n" +
                    "www.novakart.com\n"
            );
            javaMailSender.send(message);
            System.out.println("OTP sent successfully to: " + email);
        } catch (Exception e) {
            System.err.println("Error sending OTP email: " + e.getMessage());
        }
    }

    public String verifyOtp(String email, int userOtp) {
        if (userOtp < 100000 || userOtp > 999999) {
            return "Invalid OTP. OTP must be 6 digits.";
        }

        Optional<OtpEntity> otpOptional = otpRepository.findLatestOtpByEmail(email);

        if (otpOptional.isEmpty()) {
            return "No OTP found for this email address. Please request a new OTP.";
        }
        OtpEntity realOtp = otpOptional.get();

        if (realOtp.isVerified()) {
            return "This OTP has already been verified. Please request a new OTP.";
        }

        if (LocalDateTime.now().isAfter(realOtp.getExpiryTime())) {
            return "OTP has expired. Please request a new OTP.";
        }

        if (realOtp.getOtp() != userOtp) {
            return "Invalid OTP. Please enter the correct OTP.";
        }

        realOtp.setVerified(true);
        otpRepository.save(realOtp);

        return "OTP verified successfully! Your account verification is complete.";
    }

    @Async
    public void sendRegistrationSuccessEmail(String email, String name) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(email);
            message.setSubject("Welcome to NovaKart - Your Account is Ready");

            String userName = (name != null && !name.trim().isEmpty()) ? name : "Valued Customer";
            String formattedDate = LocalDateTime.now().format(DATE_FORMATTER);

            message.setText(
                    "Hello " + userName + ",\n\n" +
                    "Welcome to NovaKart! Your account has been successfully created and verified.\n\n" +
                    "Account Summary:\n" +
                    "• Name: " + userName + "\n" +
                    "• Registered Email: " + email + "\n" +
                    "• Registration Date: " + formattedDate + " (IST)\n" +
                    "• Account Status: Active & Verified\n\n" +
                    "You can now sign in and start shopping at http://localhost:5173.\n\n" +
                    "Regards,\n" +
                    "NovaKart Customer Support Team\n" +
                    "support@novakart.com | www.novakart.com\n"
            );

            javaMailSender.send(message);
        } catch (Exception e) {
            System.err.println("Error sending registration success email: " + e.getMessage());
        }
    }

    @Async
    public void sendLoginSuccessEmail(String email, String name) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(email);
            message.setSubject("Security Alert: Successful Sign-in to Your NovaKart Account");

            String userName = (name != null && !name.trim().isEmpty()) ? name : "Valued Customer";
            String formattedDate = LocalDateTime.now().format(DATE_FORMATTER);

            message.setText(
                    "Hello " + userName + ",\n\n" +
                    "We detected a new sign-in to your NovaKart account.\n\n" +
                    "Sign-In Activity Details:\n" +
                    "• Account Email: " + email + "\n" +
                    "• Date & Time: " + formattedDate + " (IST)\n" +
                    "• Status: Successful Sign-In\n" +
                    "• Platform: NovaKart Web Store\n\n" +
                    "If this was you, no further action is required.\n\n" +
                    "Did not sign in?\n" +
                    "If you did not initiate this sign-in, please reset your password immediately at http://localhost:5173 or contact our support team at support@novakart.com.\n\n" +
                    "Regards,\n" +
                    "NovaKart Security Team\n" +
                    "support@novakart.com | www.novakart.com\n"
            );

            javaMailSender.send(message);
        } catch (Exception e) {
            System.err.println("Error sending login success email: " + e.getMessage());
        }
    }

    @Async
    public void sendPasswordResetSuccessEmail(String email, String name) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(email);
            message.setSubject("Security Alert: Your NovaKart Password Was Reset Successfully");

            String userName = (name != null && !name.trim().isEmpty()) ? name : "Valued Customer";
            String formattedDate = LocalDateTime.now().format(DATE_FORMATTER);

            message.setText(
                    "Hello " + userName + ",\n\n" +
                    "Your NovaKart account password has been updated successfully.\n\n" +
                    "Security Details:\n" +
                    "• Account Email: " + email + "\n" +
                    "• Date & Time: " + formattedDate + " (IST)\n" +
                    "• Action: Password Reset Completed\n\n" +
                    "If you made this change, you can now sign in using your new password.\n\n" +
                    "If you did not request a password change, please contact our support team immediately at support@novakart.com to secure your account.\n\n" +
                    "Regards,\n" +
                    "NovaKart Security Team\n" +
                    "support@novakart.com | www.novakart.com\n"
            );

            javaMailSender.send(message);
        } catch (Exception e) {
            System.err.println("Error sending password reset confirmation email: " + e.getMessage());
        }
    }
}
