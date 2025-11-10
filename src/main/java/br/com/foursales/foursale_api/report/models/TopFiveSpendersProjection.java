package br.com.foursales.foursale_api.report.models;

import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TopFiveSpendersProjection {
    
    @Column(name = "username")
    private String username;
    
    @Column(name = "name")
    String name;
    
    @Column(name = "orders")
    Long orders;
    
    @Column(name = "products")
    Long products;
    
    @Column(name = "total")
    BigDecimal total;

}
