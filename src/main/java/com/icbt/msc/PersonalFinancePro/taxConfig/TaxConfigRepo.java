package com.icbt.msc.PersonalFinancePro.taxConfig;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TaxConfigRepo extends JpaRepository<TaxConfig, Integer> {
    Optional<TaxConfig> findByTaxConfigurationId(Integer taxConfigurationId);

    @Query(value = "SELECT tc FROM TaxConfig tc WHERE tc.taxPercentage = 0")
    List<TaxConfig> findTaxFreeAmounts();

    @Query(value = "SELECT tc FROM TaxConfig tc ORDER BY tc.lowerRange")
    List<TaxConfig> findTaxableRangesSortByRange();

    default Optional<TaxConfig> findTaxFreeAmount() {
        return findTaxFreeAmounts().stream().findFirst(); // Find the first tax free amount from the list of tax free amounts
    }
}
