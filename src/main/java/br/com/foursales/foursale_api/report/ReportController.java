package br.com.foursales.foursale_api.report;

import br.com.foursales.foursale_api.report.models.AverageOrderValueProjection;
import br.com.foursales.foursale_api.report.models.FinancialSummaryProjection;
import br.com.foursales.foursale_api.report.models.TopFiveSpendersProjection;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@PreAuthorize("hasRole('ADMIN')")
@RestController
@RequestMapping("/api/report")
@RequiredArgsConstructor
public class ReportController {

    private final ReportRepository reportRepository;

    @GetMapping("/top-five-spenders")
    public List<TopFiveSpendersProjection> searchTopFiveSpenders() {
        return reportRepository.searchTopFiveSpenders();
    }

    @GetMapping("/financial-summary")
    public FinancialSummaryProjection searchFinancialSummary() {
        return reportRepository.searchFinancialSummary();
    }

    @GetMapping("/average-order-value-per-user")
    public List<AverageOrderValueProjection> searchAverageOrderValuePerUser() {
        return reportRepository.searchAverageOrderValuePerUser();
    }

}
