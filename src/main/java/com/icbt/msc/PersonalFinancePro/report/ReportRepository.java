package com.icbt.msc.PersonalFinancePro.report;

import com.icbt.msc.PersonalFinancePro.activity.ActivityAmount;
import com.icbt.msc.PersonalFinancePro.activity.ActivityRepo;
import com.icbt.msc.PersonalFinancePro.taxConfig.TaxConfig;
import com.icbt.msc.PersonalFinancePro.taxConfig.TaxConfigRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReportRepository {

    private final ActivityRepo activityRepo;
    private final TaxConfigRepo taxConfigRepo;

    public Optional<ActivityAmount> getTotalIncomeByUserId(Integer userId, String fromDate, String toDate) {
        return this.activityRepo.calcTotalIncomeByUserId(userId, fromDate, toDate);
    }

    public Optional<ActivityAmount> getTotalInterestByUserId(Integer userId, String fromDate, String toDate) {
        return this.activityRepo.calcTotalInterestByUserId(userId, fromDate, toDate);
    }

    public Optional<ActivityAmount> getTotalOtherIncomeByUserId(Integer userId, String fromDate, String toDate) {
        return this.activityRepo.calcTotalOtherIncomeByUserId(userId, fromDate, toDate);
    }

    public Optional<Double> getTaxFreeAmount() {
        return this.taxConfigRepo.findTaxFreeAmount().map(TaxConfig::getUpperRange);
    }

    public List<TaxConfig> getTaxBrackets() {
        return this.taxConfigRepo.findTaxableRangesSortByRange();
    }
}
