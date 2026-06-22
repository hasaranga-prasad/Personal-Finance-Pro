package com.icbt.msc.PersonalFinancePro.forgotPassword;

import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ForgotPasswordRequest {
    private String email;
    private Integer otp;
    private String password;
    private String confirmPassword;
}
