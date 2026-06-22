package com.icbt.msc.PersonalFinancePro.forgotPassword;


import com.icbt.msc.PersonalFinancePro.user.User;
import jakarta.persistence.*;
import lombok.*;

import java.util.Date;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class ForgotPassword {
    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Integer fpid;
    @Column(nullable = false)
    private String otp;
    @Column(nullable = false)
    private Date expirationTime;
    @OneToOne
    private User user;


}
