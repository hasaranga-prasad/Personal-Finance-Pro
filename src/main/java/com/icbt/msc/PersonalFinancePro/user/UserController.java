package com.icbt.msc.PersonalFinancePro.user;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    @GetMapping("/user-list")
    public ResponseEntity<UserResponseDTO> getAllTaxSlabs() {
       UserResponseDTO response =userService.getAllUsers();
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}
