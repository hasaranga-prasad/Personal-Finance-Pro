package com.icbt.msc.PersonalFinancePro.auth;


import com.icbt.msc.PersonalFinancePro.user.UserResponseDTO;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication")
public class AuthenticationController {

    private final AuthenticationService service;

    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> register(
            @RequestBody RegistrationRequest request) {
        return ResponseEntity.ok(service.register(request));

    }


    @PostMapping("/authenticate")
    public ResponseEntity<UserResponseDTO> register(
            @RequestBody AuthenticationRequest request) {
        return ResponseEntity.ok(service.authenticate(request));
    }

    @PostMapping("/activate-account")
    public ResponseEntity<UserResponseDTO> confirm(@RequestBody ActivateAccountRequestDTO request) throws MessagingException {
        return ResponseEntity.ok(service.activateAccount(request));
    }


}
