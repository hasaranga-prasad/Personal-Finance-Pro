package com.icbt.msc.PersonalFinancePro.report;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class TaxBracket {

    private Integer id;
    private double lowerIncomeLimit;
    private double upperIncomeLimit;
    private double percentage;
    private double taxableIncome;
    private double taxAmount;
}
