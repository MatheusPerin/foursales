package br.com.foursales.foursale_api.report.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AverageOrderValueProjection {

    private String username;
    private String name;
    private BigDecimal averageOrderValue;

}
