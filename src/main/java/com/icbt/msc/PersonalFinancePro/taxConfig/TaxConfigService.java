package com.icbt.msc.PersonalFinancePro.taxConfig;

import java.util.List;

public interface TaxConfigService {


    TaxConfigResponseDTO getAllTaxSlabs();
    TaxConfigResponseDTO getTaxSlabById(TaxConfigDTO taxConfigDTO);
    TaxConfigResponseDTO updateTaxSlab(TaxConfigDTO taxConfigDTO);
}
