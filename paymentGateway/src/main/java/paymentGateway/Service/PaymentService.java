package paymentGateway.Service;

import com.razorpay.Order;
import paymentGateway.FeignClient.OrderClient;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import paymentGateway.Entity.PaymentOrder;
import paymentGateway.Repository.PaymentRepository;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class PaymentService {


    @Value("${razorpay.key.id}")
    private String keyId;

    @Value("${razorpay.key.secret}")
    private String keySecret;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private OrderClient orderClient; // OrderClient Autowire


    //Create Payment Order
    public String createOrder(PaymentOrder orderDetails) throws RazorpayException {

        System.out.println("Inside Service......");

        //this client through the exception
        RazorpayClient client=new RazorpayClient(keyId, keySecret);

        //We create JSON object for the Razorpay
        JSONObject orderRequest=new JSONObject();
        orderRequest.put("amount", (int)(orderDetails.getAmount()*100));//always take  valey in key value pairs
        orderRequest.put("currency", "INR");
        orderRequest.put("receipt", "txn_" + UUID.randomUUID());

        //create order form client side order takes JSON that give upper side
        Order razorpayOrder=client.orders.create(orderRequest);
        System.out.println(razorpayOrder.toString());

        orderDetails.setOrderId(razorpayOrder.get("id"));
        orderDetails.setStatus("CREATED");
        orderDetails.setCreateAt(LocalDateTime.now());

        paymentRepository.save(orderDetails);
        return razorpayOrder.toString();

       // return new JSONObject(razorpayOrder.toString()).toString(4);
    }

    public void updateOrderStatus(String paymentId, String orderId, String status) {

        PaymentOrder order = paymentRepository.findByOrderId(orderId);
        if(order == null) return;

        order.setPaymentId(paymentId);
        order.setStatus(status);
        paymentRepository.save(order);


        // 1. Order Service me status "CONFIRMED" karna
        try {
            Long dbOrderId = Long.parseLong(order.getCourseName().replace("Order #", ""));
            orderClient.updateOrderStatus(dbOrderId, "CONFIRMED");
        } catch(Exception e) {
            System.err.println("Error updating order-service status: " + e.getMessage());
        }


        if("SUCCESS".equalsIgnoreCase(status)){
            emailService.sendEmail(
                    order.getEmail(),       // Customer Email
                    order.getName(),        // Customer Name
                    order.getOrderId(),     // Order ID
                    order.getPaymentId(),   // Payment ID
                    order.getAmount(),      // Amount Paid
                    order.getCourseName()   // Product / Course Name

            );
        }

    }
}
