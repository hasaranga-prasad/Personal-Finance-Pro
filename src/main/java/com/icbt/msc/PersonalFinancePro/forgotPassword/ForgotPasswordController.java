package com.icbt.msc.PersonalFinancePro.forgotPassword;


import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class ForgotPasswordController {

    private final ForgotPasswordService forgotPasswordService;

    @PostMapping("/verify")
    public ResponseEntity<ForgotPasswordResponseDTO> verifyEmail(@RequestBody ForgotPasswordRequest request) {
        ForgotPasswordResponseDTO response = forgotPasswordService.verifyEmail(request);
        return ResponseEntity.ok(response);
    }


    @PostMapping("/verifyotp")
    public ResponseEntity<ForgotPasswordResponseDTO> verifyOtp(@RequestBody ForgotPasswordRequest request) {
        ForgotPasswordResponseDTO response = forgotPasswordService.verifyOtp(request);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    @PostMapping("/changePassword")
    public ResponseEntity<ForgotPasswordResponseDTO> changePassword(@RequestBody ForgotPasswordRequest request) {
        ForgotPasswordResponseDTO response = forgotPasswordService.changePassword(request);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }


}
