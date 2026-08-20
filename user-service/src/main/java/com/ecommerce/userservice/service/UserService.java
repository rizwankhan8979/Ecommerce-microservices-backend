package com.ecommerce.userservice.service;

import com.ecommerce.userservice.FiegnClient.NotificationClient;
import com.ecommerce.userservice.dto.*;
import com.ecommerce.userservice.exception.BadRequestException;
import com.ecommerce.userservice.exception.ResourceNotFoundException;
import com.ecommerce.userservice.exception.UserAlreadyExistsException;
import com.ecommerce.userservice.model.User;
import com.ecommerce.userservice.repository.UserRepository;
import com.ecommerce.userservice.security.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private NotificationClient notificationClient;

    @Value("${app.admin.secret-key:MY_SUPER_SECRET_ADMIN_KEY_12345}")
    private String configuredAdminSecretKey;

    // 1. Send Registration OTP
    public String sendOtp(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new BadRequestException("Email is required.");
        }
        User existingUser = userRepository.findByEmail(email.trim());
        if (existingUser != null) {
            throw new UserAlreadyExistsException("User already exists with email: " + email);
        }
        return notificationClient.sendOtp(email.trim());
    }

    // 2. Send Forgot Password OTP
    public String sendForgotPasswordOtp(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new BadRequestException("Email is required.");
        }
        User existingUser = userRepository.findByEmail(email.trim());
        if (existingUser == null) {
            throw new ResourceNotFoundException("No account found registered with email: " + email);
        }
        return notificationClient.sendOtp(email.trim());
    }

    // 3. Reset Password with OTP Verification
    public String resetPassword(ForgotPasswordRequest request) {
        if (request == null || request.getEmail() == null || request.getNewPassword() == null) {
            throw new BadRequestException("Email, OTP and new password are required.");
        }
        if (request.getNewPassword().length() < 6) {
            throw new BadRequestException("New password must be at least 6 characters long.");
        }
        if (request.getOtp() < 100000 || request.getOtp() > 999999) {
            throw new BadRequestException("Valid 6-digit OTP is required.");
        }

        User user = userRepository.findByEmail(request.getEmail().trim());
        if (user == null) {
            throw new ResourceNotFoundException("User not found with email: " + request.getEmail());
        }

        // Verify OTP with NotificationService
        VerificationDto verificationDto = new VerificationDto(request.getEmail().trim(), request.getOtp());
        String verifyResponse = notificationClient.verifyOtp(verificationDto);
        if (verifyResponse == null || !verifyResponse.contains("successfully")) {
            throw new BadRequestException("OTP Verification Failed: " + verifyResponse);
        }

        // Save updated BCrypt encrypted password
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        // Send confirmation email asynchronously
        try {
            notificationClient.sendPasswordResetSuccessEmail(user.getEmail(), user.getName());
        } catch (Exception e) {
            System.err.println("Failed to send password reset confirmation email: " + e.getMessage());
        }

        return "Password has been reset successfully! You can now sign in with your new password.";
    }

    public UserResponseDto registerNormalUser(UserRegisterRequest request) {
        if (request == null) {
            throw new BadRequestException("User registration request cannot be null.");
        }
        if (request.getName() == null || request.getName().trim().isEmpty()) {
            throw new BadRequestException("User name is required.");
        }
        if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
            throw new BadRequestException("User email is required.");
        }
        if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
            throw new BadRequestException("User password is required.");
        }
        if (request.getOtp() < 100000 || request.getOtp() > 999999) {
            throw new BadRequestException("Valid 6-digit OTP is required.");
        }

        User existingUser = userRepository.findByEmail(request.getEmail());
        if (existingUser != null) {
            throw new UserAlreadyExistsException("User already exists with email: " + request.getEmail());
        }

        // OTP Verify Gatekeeper
        VerificationDto verificationDto = new VerificationDto(
                request.getEmail(),
                request.getOtp()
        );
        String verifyResponse = notificationClient.verifyOtp(verificationDto);

        if (verifyResponse == null || !verifyResponse.contains("successfully")) {
            throw new BadRequestException("OTP Verification Failed: " + verifyResponse);
        }

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        Set<String> roles = new HashSet<>();
        roles.add("ROLE_USER");
        user.setRoles(roles);

        User savedUser = userRepository.save(user);

        // Registration Mail Call:
        try {
            notificationClient.sendRegistrationSuccessEmail(savedUser.getEmail(), savedUser.getName());
        } catch (Exception e) {
            System.err.println("Failed to send welcome email: " + e.getMessage());
        }

        return new UserResponseDto(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getRoles(),
                "User registered successfully."
        );
    }

    public UserResponseDto registerAdminUser(AdminRegisterRequest request) {
        if (request == null) {
            throw new BadRequestException("Admin registration request cannot be null.");
        }
        if (request.getName() == null || request.getName().trim().isEmpty()) {
            throw new BadRequestException("Admin name is required.");
        }
        if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
            throw new BadRequestException("Admin email is required.");
        }
        if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
            throw new BadRequestException("Admin password is required.");
        }
        if (request.getAdminSecretKey() == null || !request.getAdminSecretKey().equals(configuredAdminSecretKey)) {
            throw new BadRequestException("Invalid Admin Secret Key! Unauthorized Admin Registration Attempt.");
        }
        if (request.getOtp() < 100000 || request.getOtp() > 999999) {
            throw new BadRequestException("Valid 6-digit OTP is required.");
        }

        User existingUser = userRepository.findByEmail(request.getEmail());
        if (existingUser != null) {
            throw new UserAlreadyExistsException("User already exists with email: " + request.getEmail());
        }

        VerificationDto verificationDto = new VerificationDto(request.getEmail(), request.getOtp());
        String verifyResponse = notificationClient.verifyOtp(verificationDto);
        if (verifyResponse == null || !verifyResponse.contains("successfully")) {
            throw new BadRequestException("Admin OTP Verification Failed: " + verifyResponse);
        }

        User adminUser = new User();
        adminUser.setName(request.getName());
        adminUser.setEmail(request.getEmail());
        adminUser.setPassword(passwordEncoder.encode(request.getPassword()));

        Set<String> roles = new HashSet<>();
        roles.add("ROLE_ADMIN");
        roles.add("ROLE_USER");
        adminUser.setRoles(roles);

        User savedAdmin = userRepository.save(adminUser);

        try {
            notificationClient.sendRegistrationSuccessEmail(savedAdmin.getEmail(), savedAdmin.getName());
        } catch (Exception e) {
            System.err.println("Failed to send welcome email: " + e.getMessage());
        }

        return new UserResponseDto(
                savedAdmin.getId(),
                savedAdmin.getName(),
                savedAdmin.getEmail(),
                savedAdmin.getRoles(),
                "Admin user registered successfully."
        );
    }

    public JwtResponse loginUser(String email, String password) {
        if (email == null || email.trim().isEmpty()) {
            throw new BadRequestException("Email cannot be empty.");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new BadRequestException("Password cannot be empty.");
        }

        User user = userRepository.findByEmail(email);
        if (user == null) {
            throw new ResourceNotFoundException("User not found with email: " + email);
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BadRequestException("Invalid credentials: Password does not match.");
        }

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, password)
        );

        UserDetails userDetails = userDetailsService.loadUserByUsername(email);
        String token = jwtService.generateToken(userDetails, user.getId());

        try {
            notificationClient.sendLoginSuccessEmail(user.getEmail(), user.getName());
        } catch (Exception e) {
            System.err.println("Failed to send login notification email: " + e.getMessage());
        }

        return new JwtResponse(token, user.getEmail(), user.getRoles());
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    public User getUserByEmail(String email) {
        User user = userRepository.findByEmail(email);
        if (user == null) {
            throw new ResourceNotFoundException("User not found with email: " + email);
        }
        return user;
    }

    public User updateUser(Long id, User updateData) {
        User existingUser = getUserById(id);

        if (updateData.getName() != null && !updateData.getName().trim().isEmpty()) {
            existingUser.setName(updateData.getName().trim());
        }
        if (updateData.getPhoneNumber() != null) {
            existingUser.setPhoneNumber(updateData.getPhoneNumber().trim());
        }
        if (updateData.getAddress() != null) {
            existingUser.setAddress(updateData.getAddress().trim());
        }
        if (updateData.getPassword() != null && !updateData.getPassword().trim().isEmpty()) {
            if (updateData.getPassword().length() < 6) {
                throw new BadRequestException("Password must be at least 6 characters long.");
            }
            existingUser.setPassword(passwordEncoder.encode(updateData.getPassword().trim()));
        }

        return userRepository.save(existingUser);
    }
}
