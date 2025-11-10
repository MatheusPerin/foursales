package br.com.foursales.foursale_api.report.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FinancialSummaryProjection {

    private BigDecimal totalOutbound;
    private BigDecimal totalInbound;
    private BigDecimal profit;

}
