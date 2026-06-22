package com.icbt.msc.PersonalFinancePro.report;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class ReportController {

    private final ReportServiceImpl reportService;
    @PostMapping("/generate-report")
    public ResponseEntity<ReportResponseDTO> generateReport(@RequestBody ReportDto reportDto) {
        final ReportResponseDTO reportResponseDTO = this.reportService.generateReport(reportDto);
        return ResponseEntity.ok(reportResponseDTO);
    }
}
