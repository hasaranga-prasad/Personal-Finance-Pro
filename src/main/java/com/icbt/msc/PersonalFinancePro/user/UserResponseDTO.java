package com.icbt.msc.PersonalFinancePro.user;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;



@Data
@Builder
@Component
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserResponseDTO {
    private int statusCode;
    private Object data;
    private Integer id;
    private Boolean status;
    private String error;
    private String message;
    private String name;
    private String email;
    private String phoneNumber;
    private String userRole;
    private String token;
    private String refreshToken;
    private String expirationTime;

}
