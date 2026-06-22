package com.icbt.msc.PersonalFinancePro.taxType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TaxTypeDTO {
    private Integer taxTypeId;
    private String taxTypeName;
    private LocalDateTime dateCreated;
    private LocalDateTime dateUpdated;
}
