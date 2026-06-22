package com.icbt.msc.PersonalFinancePro.auth;

import com.icbt.msc.PersonalFinancePro.activity.ActivityRepo;
import com.icbt.msc.PersonalFinancePro.email.EmailService;
import com.icbt.msc.PersonalFinancePro.email.EmailTemplateName;
import com.icbt.msc.PersonalFinancePro.role.RoleRepo;
import com.icbt.msc.PersonalFinancePro.security.JwtService;
import com.icbt.msc.PersonalFinancePro.token.Token;
import com.icbt.msc.PersonalFinancePro.token.TokenRepo;
import com.icbt.msc.PersonalFinancePro.user.User;
import com.icbt.msc.PersonalFinancePro.user.UserRepo;
import com.icbt.msc.PersonalFinancePro.user.UserResponseDTO;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;


@Service
@RequiredArgsConstructor
public class AuthenticationService {
    private final RoleRepo roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserRepo userRepository;
    private final TokenRepo tokenRepository;
    private final EmailService emailService;
    private final AuthenticationManager authenticationManager;
    @Value("${spring.application.mailing.frontend.activation-url}")
    private String activationUrl;
    private final JwtService jwtService;
    private final ActivityRepo activityRepo;



    @Transactional
    public UserResponseDTO register(RegistrationRequest request) {

        if (request.getName() == null || request.getName().trim().isEmpty()) {
            return UserResponseDTO.builder()
                    .statusCode(400)
                    .error("Name is required")
                    .message("Registration failed. Name cannot be empty.")
                    .build();
        }

        if (request.getEmail() == null || request.getEmail().trim().isEmpty() || !isValidEmail(request.getEmail())) {
            return UserResponseDTO.builder()
                    .statusCode(400)
                    .error("Invalid email format")
                    .message("Registration failed. Please provide a valid email address.")
                    .build();
        }

        if (request.getPassword() == null || request.getPassword().trim().isEmpty() || request.getPassword().length() < 8) {
            return UserResponseDTO.builder()
                    .statusCode(400)
                    .error("Weak password")
                    .message("Registration failed. Password must be at least 8 characters long.")
                    .build();
        }

        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            return UserResponseDTO.builder()
                    .statusCode(409)
                    .error("Email already registered")
                    .message("Registration failed. Email is already in use.")
                    .build();
        }

        // Check if user role exists
        var optionalUserRole = roleRepository.findByName("User");
        if (optionalUserRole.isEmpty()) {
            return UserResponseDTO.builder()
                    .statusCode(500)
                    .error("Role User was not initialized")
                    .message("Registration failed due to missing role configuration.")
                    .build();
        }

        var userRole = optionalUserRole.get();

        var user = User.builder()
                .name(request.getName())
                .createdDate(LocalDateTime.now())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .accountLocked(false)
                .enabled(false)
                .roles(List.of(userRole))
                .build();

        userRepository.save(user);
        sendValidationEmail(user);

        return UserResponseDTO.builder()
                .statusCode(201)
                .message("User registered successfully. Please check your email to activate the account.")
                .name(user.fullName())
                .email(user.getEmail())
                .userRole(userRole.getName())
                .build();
    }

    private boolean isValidEmail(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    }


    private void sendValidationEmail(User user) {
        UserResponseDTO response = new UserResponseDTO();

        if (user == null) {
            response.setStatusCode(400);
            response.setError("User cannot be null");
            response.setMessage("Failed to send activation email: User information is missing.");
            return;
        }
        var newToken = generateAndSaveActivationToken(user);
        if (newToken.isEmpty()) {
            response.setStatusCode(500);
            response.setError("Token generation failed");
            response.setMessage("Failed to generate the activation token.");
            return;
        }

        try {

            boolean emailSent = emailService.sendEmail(
                    user.getEmail(),
                    user.fullName(),
                    EmailTemplateName.ACTIVATE_ACCOUNT,
                    activationUrl,
                    newToken,
                    "Account activation"
            );

            if (!emailSent) {
                response.setStatusCode(500);
                response.setError("Email sending failed");
                response.setMessage("Failed to send the activation email.");
            } else {
                response.setStatusCode(200);
                response.setMessage("Activation email sent successfully.");
            }
        } catch (MessagingException e) {
            response.setStatusCode(500);
            response.setError("MessagingException");
            response.setMessage("Error occurred while sending the activation email: " + e.getMessage());
        } catch (Exception e) {
            response.setStatusCode(500);
            response.setError("InternalServerError");
            response.setMessage("An unexpected error occurred: " + e.getMessage());
        }

    }


    private String generateAndSaveActivationToken(User user) {
        //gen Token
        String generatedToken = generateActivationCode(6);
        var token = Token.builder()
                .token(generatedToken)
                .createdAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusMinutes(15))
                .user(user)
                .build();
        tokenRepository.save(token);
        return generatedToken;


    }

    public String generateActivationCode(int length) {
        String characters = "0123456789";
        StringBuilder codeBuilder = new StringBuilder();
        SecureRandom secureRandom = new SecureRandom();
        for (int i = 0; i < length; i++) {
            int randomIndex = secureRandom.nextInt(characters.length());
            codeBuilder.append(characters.charAt(randomIndex));

        }
        return codeBuilder.toString();
    }

    public UserResponseDTO authenticate(AuthenticationRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                request.getEmail(),
                request.getPassword()
        ));
        var roleName = userRepository.findRoleNameByEmail(request.getEmail());
        var user = userRepository.findByEmail(request.getEmail())
                .orElseThrow();
boolean hasActivities = true;

        if ("Admin".equalsIgnoreCase(roleName)) {
            user.setStatus(true);
        } else {
          hasActivities = activityRepo.existsByUserId(user.getId());
            user.setStatus(hasActivities);
        }
        userRepository.save(user);
        var jwtToken = jwtService.generateToken(user);
        return UserResponseDTO.builder()
                .userRole(roleName)
                .id(user.getId())
                .name(user.fullName())
                .status(hasActivities)
                .email(user.getEmail())
                .token(jwtToken)
                .statusCode(200)
                .message("User Login successfully")
                .build();
    }

    public UserResponseDTO activateAccount(ActivateAccountRequestDTO request) {
        String token = request.getToken();

        if (token == null || token.isBlank()) {
            return UserResponseDTO.builder()
                    .statusCode(400)
                    .error("Invalid request")
                    .message("Token is required for activation.")
                    .build();
        }

        Optional<Token> optionalToken = tokenRepository.findByToken(token);

        if (optionalToken.isEmpty()) {
            return UserResponseDTO.builder()
                    .statusCode(400)
                    .error("Invalid activation token")
                    .message("Please check your email for the correct activation link.")
                    .build();
        }

        Token savedToken = optionalToken.get();

        if (LocalDateTime.now().isAfter(savedToken.getExpiresAt())) {
            sendValidationEmail(savedToken.getUser());
            return UserResponseDTO.builder()
                    .statusCode(400)
                    .error("Activation token expired")
                    .message("A new activation token has been sent to your email.")
                    .build();
        }

        Optional<User> optionalUser = userRepository.findById(savedToken.getUser().getId());

        if (optionalUser.isEmpty()) {
            return UserResponseDTO.builder()
                    .statusCode(404)
                    .error("User not found")
                    .message("The user associated with this token does not exist.")
                    .build();
        }

        User user = optionalUser.get();
        user.setEnabled(true);
        userRepository.save(user);

        savedToken.setValidatedAt(LocalDateTime.now());
        tokenRepository.save(savedToken);

        return UserResponseDTO.builder()
                .statusCode(200)
                .message("Account activated successfully.")
                .build();
    }


}
