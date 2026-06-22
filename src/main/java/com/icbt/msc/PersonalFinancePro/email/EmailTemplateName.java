package com.icbt.msc.PersonalFinancePro.email;

import lombok.Getter;

@Getter
public enum EmailTemplateName {
    ACTIVATE_ACCOUNT("activate_account"),
    OTP_VERIFICATION("otp_verification");
    private final String name;
    EmailTemplateName(String name){
        this.name = name;

    }
}
