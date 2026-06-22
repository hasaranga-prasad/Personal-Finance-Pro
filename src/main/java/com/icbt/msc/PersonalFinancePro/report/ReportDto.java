package com.icbt.msc.PersonalFinancePro.report;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReportDto {

    private Integer userId;
    private LocalDate taxYearStartDate;
    private LocalDate taxYearEndDate;
    private Double expenditureSolarAmount;
    private Double taxCreditT10;
    private Double whtPaid;
    private Double lastYearTaxCredit;
}
