package com.icbt.msc.PersonalFinancePro.user;



import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserListDTO {
    private Integer id;
    private String userName;
    private String userRole;
    private String email;
}
