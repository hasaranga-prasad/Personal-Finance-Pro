package com.icbt.msc.PersonalFinancePro.taxConfig;

import com.icbt.msc.PersonalFinancePro.taxType.TaxType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class TaxConfig {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer taxConfigurationId;
    @ManyToOne
    @JoinColumn(name = "TAX_TYPE_ID", nullable = false)
    private TaxType taxType;
    private Double lowerRange;
    private Double upperRange;
    private Double taxPercentage;
    private LocalDateTime dateCreated;
    private LocalDateTime dateUpdated;

}
