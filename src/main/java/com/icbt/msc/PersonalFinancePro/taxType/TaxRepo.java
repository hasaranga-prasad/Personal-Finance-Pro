package com.icbt.msc.PersonalFinancePro.taxType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TaxRepo extends JpaRepository<TaxType, Integer> {

}
