package com.ecommerce.userservice.dto;

public class VerificationDto {

    private String email;
    private int userOtp;
    public VerificationDto() {
    }
    public VerificationDto(String email, int userOtp) {
        this.email = email;
        this.userOtp = userOtp;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public int getUserOtp() {
        return userOtp;
    }

    public void setUserOtp(int userOtp) {
        this.userOtp = userOtp;
    }
}
