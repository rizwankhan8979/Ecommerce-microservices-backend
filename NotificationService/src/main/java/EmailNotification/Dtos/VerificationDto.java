package EmailNotification.Dtos;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
public class VerificationDto {

   private String email;
    private int userOtp;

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
