package com.icbt.msc.PersonalFinancePro.report;
import com.icbt.msc.PersonalFinancePro.activity.ActivityAmount;
import com.icbt.msc.PersonalFinancePro.taxConfig.TaxConfig;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Slf4j
@Service
@Getter(AccessLevel.PROTECTED)
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private final ReportRepository reportRepository;

    @Override
    public ReportResponseDTO generateReport(ReportDto reportDto) {
        String fromDate = reportDto.getTaxYearStartDate().format(this.getFormatter());
        String toDate = reportDto.getTaxYearEndDate().format(this.getFormatter());

        final double employmentIncome = this.getReportRepository().getTotalIncomeByUserId(reportDto.getUserId(), fromDate, toDate)
                .map(ActivityAmount::totalAmount)
                .orElse(0.00);

        final double interestIncome = this.getReportRepository().getTotalInterestByUserId(reportDto.getUserId(), fromDate, toDate)
                .map(ActivityAmount::totalAmount)
                .orElse(0.00);

        final double otherIncome = this.getReportRepository().getTotalOtherIncomeByUserId(reportDto.getUserId(), fromDate, toDate)
                .map(ActivityAmount::totalAmount)
                .orElse(0.00);

        final double totalIncome = employmentIncome + interestIncome + otherIncome;
        log.info("Total Income: {}", totalIncome);
        log.info("Employment Income: {}", employmentIncome);

        final double taxFreeAmount = this.findTaxFreeAmount();
        List<TaxBracket> taxBrackets = this.calcTaxableRanges(totalIncome, taxFreeAmount);

        double expenditureSolarAmount = this.toDefault(reportDto.getExpenditureSolarAmount());

        TaxReportInfo reportInfo = TaxReportInfo.builder()
                .userId(reportDto.getUserId())
                .taxYearStartDate(fromDate)
                .taxYearEndDate(toDate)
                .totalEmploymentIncome(BigDecimal.valueOf(employmentIncome))
                .totalInterestIncome(BigDecimal.valueOf(interestIncome))
                .totalOtherIncome(BigDecimal.valueOf(otherIncome))
                .taxableIncome(BigDecimal.valueOf(this.calcTaxableIncome(totalIncome, taxFreeAmount, expenditureSolarAmount)))
                .totalIncome(BigDecimal.valueOf(totalIncome))
                .taxTable(taxBrackets)
                .taxFreeAmount(BigDecimal.valueOf(taxFreeAmount))
                .totalTaxAmount(BigDecimal.valueOf(this.calcTotalTaxAmount(taxBrackets)))
                .expenditureSolarAmount(expenditureSolarAmount)
                .taxCreditT10(reportDto.getTaxCreditT10())
                .whtPaid(reportDto.getWhtPaid())
                .lastYearTaxCredit(reportDto.getLastYearTaxCredit())
                .build();

        return ReportResponseDTO.builder().reportInfo(reportInfo).build();
    }

    private double toDefault(Double value) {
        return Optional.ofNullable(value).orElse(0.00);
    }

    private double calcTaxableIncome(double totalIncome, double taxFreeAmount, double expenditureSolarAmount) {
        return totalIncome - taxFreeAmount - expenditureSolarAmount;
    }

    private double calcTotalTaxAmount(List<TaxBracket> taxBrackets) {
        return taxBrackets.stream().mapToDouble(TaxBracket::getTaxAmount).sum();
    }

    private double findTaxFreeAmount() {
        return this.getReportRepository().getTaxFreeAmount().orElse(0.00);
    }

    private List<TaxBracket> calcTaxableRanges(double totalIncome, double taxFreeAmount) {
        if (totalIncome < 0) {
            throw new IllegalArgumentException("Total income cannot be negative");
        }

        final List<TaxBracket> taxBrackets = new ArrayList<>();

        double remainingTaxableIncome = Math.max(0, totalIncome - taxFreeAmount);

        for (TaxConfig taxConfig : this.getReportRepository().getTaxBrackets()) {
            if (taxConfig.getTaxPercentage() == 0.00) {
                continue; // Skip tax-free bracket
            }

            final double bracketSize = this.calcTaxBracketSize(taxConfig.getLowerRange(), taxConfig.getUpperRange());
            final double taxableAmount = Math.min(bracketSize, remainingTaxableIncome);

            // Skip if no taxable amount in this bracket
            if (taxableAmount <= 0) {
                continue;
            }

            // Create and add tax bracket
            TaxBracket taxBracket = this.calcTaxBracket(
                    taxConfig.getTaxConfigurationId(),
                    taxableAmount,
                    taxConfig.getTaxPercentage(),
                    taxConfig.getLowerRange(),
                    taxConfig.getUpperRange());

            taxBrackets.add(taxBracket);

            // Reduce remaining taxable income
            remainingTaxableIncome -= taxableAmount;

            // Exit early if no more taxable income
            if (remainingTaxableIncome <= 0) {
                break;
            }
        }

        return taxBrackets;
    }

    private TaxBracket calcTaxBracket(int id, Double taxableIncome, Double percentage, Double lowerLimit, Double upperLimit) {
        return TaxBracket.builder()
                .id(id)
                .percentage(percentage)
                .taxableIncome(taxableIncome >= 0 ? taxableIncome : 0.00)
                .taxAmount(taxableIncome * percentage / 100)
                .lowerIncomeLimit(lowerLimit)
                .upperIncomeLimit(upperLimit)
                .build();
    }

    private double calcTaxBracketSize(Double lowerLimit, Double upperLimit) {
        return (Objects.isNull(upperLimit) || upperLimit == -1) ? Double.MAX_VALUE : upperLimit - Objects.requireNonNullElse(lowerLimit, 0.0);
    }
}
