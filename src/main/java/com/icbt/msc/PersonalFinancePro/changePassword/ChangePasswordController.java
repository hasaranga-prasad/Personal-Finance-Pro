package com.icbt.msc.PersonalFinancePro.changePassword;

import com.icbt.msc.PersonalFinancePro.user.UserResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class ChangePasswordController {
    private final ChangePasswordService service;
    @PostMapping("/changePassword")
    public ResponseEntity<UserResponseDTO> changePassword(
            @RequestBody ChangePasswordRequest request,
            Principal connectedUser) {

        return ResponseEntity.ok( service.changePassword(request, connectedUser));
    }

}
