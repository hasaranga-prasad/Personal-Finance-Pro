package com.icbt.msc.PersonalFinancePro.taxType;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.*;

import java.time.LocalDateTime;


@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class TaxType {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer taxTypeId;
    private String taxTypeName;
    private LocalDateTime dateCreated;
    private LocalDateTime dateUpdated;
}
