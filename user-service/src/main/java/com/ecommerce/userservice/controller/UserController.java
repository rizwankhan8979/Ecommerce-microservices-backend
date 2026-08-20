package com.ecommerce.userservice.controller;

import com.ecommerce.userservice.dto.AdminRegisterRequest;
import com.ecommerce.userservice.dto.ForgotPasswordRequest;
import com.ecommerce.userservice.dto.JwtResponse;
import com.ecommerce.userservice.dto.UserRegisterRequest;
import com.ecommerce.userservice.dto.UserResponseDto;
import com.ecommerce.userservice.model.User;
import com.ecommerce.userservice.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/send-otp")
    public ResponseEntity<String> sendOtp(@RequestParam("email") String email) {
        String res = userService.sendOtp(email);
        return ResponseEntity.ok(res);
    }

    @PostMapping("/forgot-password/send-otp")
    public ResponseEntity<String> sendForgotPasswordOtp(@RequestParam("email") String email) {
        String res = userService.sendForgotPasswordOtp(email);
        return ResponseEntity.ok(res);
    }

    @PostMapping("/forgot-password/reset")
    public ResponseEntity<String> resetPassword(@RequestBody ForgotPasswordRequest request) {
        String res = userService.resetPassword(request);
        return ResponseEntity.ok(res);
    }

    @PostMapping("/registernormaluser")
    public ResponseEntity<UserResponseDto> registerUser(@RequestBody UserRegisterRequest request) {
        UserResponseDto res = userService.registerNormalUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(res);
    }

    @PostMapping("/registeradminuser")
    public ResponseEntity<UserResponseDto> registerAdminUser(@RequestBody AdminRegisterRequest request) {
        UserResponseDto res = userService.registerAdminUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(res);
    }

    @PostMapping("/login")
    public ResponseEntity<JwtResponse> loginUser(@RequestBody User user) {
        JwtResponse res = userService.loginUser(user.getEmail(), user.getPassword());
        return ResponseEntity.ok(res);
    }

    @GetMapping("/email")
    public ResponseEntity<User> getUserByEmail(@RequestParam("email") String email) {
        User user = userService.getUserByEmail(email);
        return ResponseEntity.ok(user);
    }

    @GetMapping("/getall")
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> res = userService.getAllUsers();
        return ResponseEntity.ok(res);
    }

    @GetMapping("/get/{id}")
    public ResponseEntity<User> getUserById(@PathVariable("id") Long id) {
        User user = userService.getUserById(id);
        return ResponseEntity.ok(user);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<User> updateUser(@PathVariable("id") Long id, @RequestBody User user) {
        User updatedUser = userService.updateUser(id, user);
        return ResponseEntity.ok(updatedUser);
    }
}
