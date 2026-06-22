package com.icbt.msc.PersonalFinancePro.forgotPassword;


import com.icbt.msc.PersonalFinancePro.auth.AuthenticationService;
import com.icbt.msc.PersonalFinancePro.email.EmailService;
import com.icbt.msc.PersonalFinancePro.email.EmailTemplateName;
import com.icbt.msc.PersonalFinancePro.user.User;
import com.icbt.msc.PersonalFinancePro.user.UserRepo;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ForgotPasswordService {

    private final UserRepo userRepository;
    private final ForgotPasswordRepository forgotPasswordRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    @Value("${spring.application.mailing.frontend.activationUrl2}")
    private String activationUrl2;
    private final AuthenticationService authenticationService;
    @Value("${otp.expiration.minutes}")
    private long otpExpirationMinutes;

    @Transactional
    public ForgotPasswordResponseDTO verifyEmail(ForgotPasswordRequest request) {
        try {

            if (request == null || request.getEmail() == null || request.getEmail().isEmpty()) {
                log.error("Invalid request: User Email is missing");
                return ForgotPasswordResponseDTO.builder()
                        .statusCode(400)
                        .message("User Email cannot be empty")
                        .build();
            }

            User user = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> {
                        log.error("User not found for Email: {}", request.getEmail());
                        return new UsernameNotFoundException("Please provide a valid User Email");
                    });


            String otp = authenticationService.generateActivationCode(6);


            ForgotPassword forgotPassword = forgotPasswordRepository.findByUser(user)
                    .orElse(new ForgotPassword());

            forgotPassword.setUser(user);
            forgotPassword.setOtp(otp);
            forgotPassword.setExpirationTime(new Date(System.currentTimeMillis() + otpExpirationMinutes * 60 * 1000));


            forgotPasswordRepository.save(forgotPassword);


            try {
                boolean emailSent = emailService.sendEmail(
                        user.getEmail(),
                        user.fullName(),
                        EmailTemplateName.OTP_VERIFICATION,
                        activationUrl2,
                        otp,
                        "OTP Verification"
                );

                if (emailSent) {
                    log.info("OTP successfully sent to {}", user.getEmail());
                    return ForgotPasswordResponseDTO.builder()
                            .statusCode(200)
                            .message("Activation OTP email sent successfully.")
                            .build();
                } else {
                    log.error("Failed to send activation email to {}", user.getEmail());
                    return ForgotPasswordResponseDTO.builder()
                            .statusCode(500)
                            .message("Failed to send the activation email.")
                            .build();
                }
            } catch (MessagingException e) {
                log.error("Email sending error: {}", e.getMessage());
                return ForgotPasswordResponseDTO.builder()
                        .statusCode(500)
                        .message("Error occurred while sending the activation email.")
                        .build();
            } catch (Exception e) {
                log.error("Unexpected email error: {}", e.getMessage());
                return ForgotPasswordResponseDTO.builder()
                        .statusCode(500)
                        .message("An unexpected error occurred while sending the email.")
                        .build();
            }

        } catch (UsernameNotFoundException e) {
            log.error("User not found: {}", e.getMessage());
            return ForgotPasswordResponseDTO.builder()
                    .statusCode(404)
                    .message(e.getMessage())
                    .build();
        } catch (DataAccessException e) {
            log.error("Database error: {}", e.getMessage());
            return ForgotPasswordResponseDTO.builder()
                    .statusCode(500)
                    .message("Database error occurred. Please try again.")
                    .build();
        } catch (Exception e) {
            log.error("Unexpected error: {}", e.getMessage());
            return ForgotPasswordResponseDTO.builder()
                    .statusCode(500)
                    .message("An unexpected error occurred.")
                    .build();
        }
    }


    @Transactional
    public ForgotPasswordResponseDTO verifyOtp(ForgotPasswordRequest request) {
        try {

            User user = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> {
                        log.error("Invalid User Email: {}", request.getEmail());
                        return new UsernameNotFoundException("Invalid User Email");
                    });
            Optional<ForgotPassword> optionalFp = forgotPasswordRepository.findByOtpAndUser(request.getOtp(), user);
            if (optionalFp.isEmpty()) {
                log.warn("Invalid OTP provided for email: {}", request.getEmail());
                return ForgotPasswordResponseDTO.builder()
                        .statusCode(HttpStatus.BAD_REQUEST.value())
                        .message("Invalid OTP for Email " + request.getEmail())
                        .build();
            }

            ForgotPassword fp = optionalFp.get();
            if (fp.getExpirationTime().before(new Date())) {
                forgotPasswordRepository.delete(fp);
                log.info("OTP expired for email: {}. Expiration time: {}", request.getEmail(), fp.getExpirationTime());

                ForgotPasswordRequest newRequest = ForgotPasswordRequest.builder()
                        .email(fp.getUser().getEmail())
                        .build();
                verifyEmail(newRequest);

                return ForgotPasswordResponseDTO.builder()
                        .statusCode(HttpStatus.EXPECTATION_FAILED.value())
                        .message("OTP has expired. A new OTP has been sent.")
                        .build();
            }

            // OTP is valid, update user password status
            user.setForgotPasswordStatus(true);
            user.setPasswordChangeExpirationTime(new Date(System.currentTimeMillis() + otpExpirationMinutes * 60 * 1000));
            // Enable the user
            user.setEnabled(true);
            userRepository.save(user);

            log.info("OTP verified successfully for user: {}", user.getEmail());

            return ForgotPasswordResponseDTO.builder()
                    .statusCode(HttpStatus.OK.value())
                    .message("OTP verified successfully!")
                    .build();
        } catch (UsernameNotFoundException e) {
            log.error("User not found for email: {}", request.getEmail());
            return ForgotPasswordResponseDTO.builder()
                    .statusCode(HttpStatus.BAD_REQUEST.value())
                    .message("User not found for provided email.")
                    .build();
        } catch (Exception e) {
            log.error("Error verifying OTP for email {}: {}", request.getEmail(), e.getMessage());
            return ForgotPasswordResponseDTO.builder()
                    .statusCode(HttpStatus.INTERNAL_SERVER_ERROR.value())
                    .message("An error occurred while verifying the OTP.")
                    .build();
        }
    }


    @Transactional
    public ForgotPasswordResponseDTO changePassword(ForgotPasswordRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException("User not found with UserId: " + request.getEmail()));

        if (!user.isForgotPasswordStatus()) {
            return ForgotPasswordResponseDTO.builder()
                    .statusCode(HttpStatus.FORBIDDEN.value())
                    .message("Password change request is not enabled. Please initiate a new request.")
                    .build();
        }

        if (user.getPasswordChangeExpirationTime().before(new Date())) {
            user.setForgotPasswordStatus(false);
            userRepository.save(user);
            return ForgotPasswordResponseDTO.builder()
                    .statusCode(HttpStatus.EXPECTATION_FAILED.value())
                    .message("Password change request has expired. Please request a new one.")
                    .build();
        }

        if (!Objects.equals(request.getPassword(), request.getConfirmPassword())) {
            return ForgotPasswordResponseDTO.builder()
                    .statusCode(HttpStatus.EXPECTATION_FAILED.value())
                    .message("Passwords do not match. Please try again.")
                    .build();
        }

        // Check password length
        if (request.getPassword().length() < 8) {
            return ForgotPasswordResponseDTO.builder()
                    .statusCode(HttpStatus.EXPECTATION_FAILED.value())
                    .message("Password must be at least 8 characters long.")
                    .build();
        }

        // Encrypt password before saving
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setForgotPasswordStatus(false);
        userRepository.save(user);

        return ForgotPasswordResponseDTO.builder()
                .statusCode(HttpStatus.OK.value())
                .message("Password has been successfully changed!")
                .build();
    }



}
