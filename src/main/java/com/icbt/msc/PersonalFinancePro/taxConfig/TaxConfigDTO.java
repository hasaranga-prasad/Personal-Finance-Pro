package com.icbt.msc.PersonalFinancePro.taxConfig;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TaxConfigDTO {
    private Integer taxConfigurationId;
    private Double lowerRange;
    private Double upperRange;
    private Double taxPercentage;

}
