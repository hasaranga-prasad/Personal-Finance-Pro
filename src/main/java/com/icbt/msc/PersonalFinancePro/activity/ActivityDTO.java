package com.icbt.msc.PersonalFinancePro.activity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ActivityDTO {
    private Integer activityId;
    private LocalDate activityDate;
    private Double amount;
    private Integer categoryId;
    private Integer subCategoryId;
    private Integer activityTypeId;
    private Integer userId;
}
