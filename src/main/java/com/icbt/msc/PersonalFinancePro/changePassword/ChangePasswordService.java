package com.icbt.msc.PersonalFinancePro.changePassword;

import com.icbt.msc.PersonalFinancePro.user.User;
import com.icbt.msc.PersonalFinancePro.user.UserRepo;
import com.icbt.msc.PersonalFinancePro.user.UserResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;

@Service
@RequiredArgsConstructor
public class ChangePasswordService {
    private final PasswordEncoder passwordEncoder;
    private final UserRepo repository;

    public UserResponseDTO changePassword(ChangePasswordRequest request, Principal connectedUser) {
        try {
            if (!(connectedUser instanceof UsernamePasswordAuthenticationToken authToken)) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated");
            }

            var user = (User) authToken.getPrincipal();

            if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Current password is incorrect");
            }

            if (!request.getNewPassword().equals(request.getConfirmPassword())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "New password and confirm password do not match");
            }

            if (request.getNewPassword().length() < 8) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "New password must be at least 8 characters long");
            }

            user.setPassword(passwordEncoder.encode(request.getNewPassword()));
            repository.save(user);

            return UserResponseDTO.builder()
                    .statusCode(200)
                    .message("Password changed successfully")
                    .build();

        } catch (ResponseStatusException ex) {
            return UserResponseDTO.builder()
                    .statusCode(ex.getStatusCode().value())
                    .message(ex.getReason()) // Returns specific error message
                    .build();
        } catch (Exception ex) {
            // Log the exception for debugging
            ex.printStackTrace();
            return UserResponseDTO.builder()
                    .statusCode(500)
                    .message("An unexpected error occurred")
                    .build();
        }
    }


}
