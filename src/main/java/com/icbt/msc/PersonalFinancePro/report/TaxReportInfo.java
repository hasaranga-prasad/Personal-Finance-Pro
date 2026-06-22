package com.icbt.msc.PersonalFinancePro.report;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
public class TaxReportInfo {

    private Integer userId;
    private String taxYearStartDate;
    private String taxYearEndDate;

    private BigDecimal totalEmploymentIncome;
    private BigDecimal totalInterestIncome;
    private BigDecimal totalOtherIncome;
    private BigDecimal totalIncome;

    private BigDecimal taxFreeAmount;
    private Double expenditureSolarAmount;
    private BigDecimal taxableIncome;

    @Builder.Default
    private List<TaxBracket> taxTable = new ArrayList<>();
    private BigDecimal totalTaxAmount;

    private Double taxCreditT10;
    private Double whtPaid;
    private Double lastYearTaxCredit;
}
