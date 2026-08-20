package EmailNotification.Controller;

import EmailNotification.Dtos.MailDto;
import EmailNotification.Dtos.VerificationDto;
import EmailNotification.Service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/notification")
public class NotificationController {

    @Autowired
    private EmailService emailService;

    @PostMapping("/sendmessage")
    public ResponseEntity<String> sendEmail(@RequestBody MailDto mailDto){
        emailService.SendEmail(
                mailDto.getEmail(),
                mailDto.getSubject(),
                mailDto.getBody());
        return ResponseEntity.ok("Mail Send Successfully");
    }

    @PostMapping("/payment")
    public ResponseEntity<String> paymentSuccess(
            @RequestParam String email,
            @RequestParam String paymentId,
            @RequestParam double amount) {
        emailService.sendPaymentSuccessEmail(email, paymentId, amount);
        return ResponseEntity.ok("Payment success email sent");
    }

    @PostMapping("/send-otp")
    public ResponseEntity<String> sendOtp(@RequestParam String email) {
        emailService.sendOtp(email);
        return ResponseEntity.ok("OTP sent successfully");
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<String> verifyOtp(@RequestBody VerificationDto dto) {
        String response = emailService.verifyOtp(dto.getEmail(), dto.getUserOtp());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/register-success")
    public ResponseEntity<String> registrationSuccess(@RequestParam String email, @RequestParam(required = false) String name) {
        emailService.sendRegistrationSuccessEmail(email, name);
        return ResponseEntity.ok("Registration success email sent successfully");
    }

    @PostMapping("/login")
    public ResponseEntity<String> loginSuccess(@RequestParam String email,
                                               @RequestParam(required = false) String name) {
        emailService.sendLoginSuccessEmail(email, name);
        return ResponseEntity.ok("Login success email sent");
    }

    @PostMapping("/password-reset-success")
    public ResponseEntity<String> passwordResetSuccess(@RequestParam String email,
                                                       @RequestParam(required = false) String name) {
        emailService.sendPasswordResetSuccessEmail(email, name);
        return ResponseEntity.ok("Password reset confirmation email sent successfully");
    }

}
