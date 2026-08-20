package com.ecommerce.userservice.FiegnClient;

import com.ecommerce.userservice.dto.VerificationDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "NOTIFICATIONSERVICE")
public interface NotificationClient {

    @PostMapping("/notification/send-otp")
    String sendOtp(@RequestParam("email") String email);

    @PostMapping("/notification/verify-otp")
    String verifyOtp(@RequestBody VerificationDto verificationDto);

    @PostMapping("/notification/register-success")
    String sendRegistrationSuccessEmail(@RequestParam("email") String email,
                                        @RequestParam("name") String name);

    @PostMapping("/notification/login")
    String sendLoginSuccessEmail(@RequestParam("email") String email,
                                 @RequestParam("name") String name);

    @PostMapping("/notification/password-reset-success")
    String sendPasswordResetSuccessEmail(@RequestParam("email") String email,
                                         @RequestParam("name") String name);

}
