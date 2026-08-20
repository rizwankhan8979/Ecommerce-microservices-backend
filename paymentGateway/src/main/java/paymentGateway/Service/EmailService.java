package paymentGateway.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender javaMailSender;
    public void sendEmail(String toEmail, String name, String orderId, String paymentId, Double amount, String productName) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Payment Receipt - Order #" + (orderId != null ? orderId : "NOVA") + " | NovaKart");

        String userName = (name != null && !name.trim().isEmpty()) ? name : "Valued Customer";
        String formattedAmount = (amount != null) ? String.format("%,.2f", amount) : "0.00";

        String emailText = "Hello " + userName + ",\n\n"
                + "Thank you for your purchase! We have successfully received your payment for Order #" + (orderId != null ? orderId : "NOVA") + ".\n\n"
                + "Payment Receipt:\n"
                + "• Order ID: " + (orderId != null ? orderId : "NOVA") + "\n"
                + "• Payment Transaction ID: " + paymentId + "\n"
                + "• Amount Paid: ₹" + formattedAmount + "\n"
                + "• Payment Method: Online (Razorpay Secured)\n"
                + "• Status: Completed & Confirmed\n\n"
                + "Order Status & Delivery:\n"
                + "Your items are currently being packed and prepared for dispatch. You will receive a tracking update once your package is handed over to our courier partner.\n\n"
                + "You can view your invoice and track live delivery anytime under 'My Orders' at www.novakart.com.\n\n"
                + "If you have any questions regarding this transaction, please contact our support team at support@novakart.com.\n\n"
                + "Regards,\n"
                + "NovaKart Billing & Payments Team\n"
                + "www.novakart.com\n";

        message.setText(emailText);
        javaMailSender.send(message);
    }
}
