package br.com.foursales.foursale_api.poduct.models;

import br.com.foursales.foursale_api.poduct.enums.ProductCategory;

import java.math.BigDecimal;
import java.util.Optional;

public interface ProductProjection {

    Long getId();
    String getName();
    String getDescription();
    String getCategory();
    BigDecimal getPrice();

    default ProductModel toProductModel() {
        return ProductModel.builder()
            .id(getId())
            .name(getName())
            .description(getDescription())
            .category(Optional.ofNullable(getCategory()).map(ProductCategory::valueOf).orElse(null))
            .price(getPrice())
        .build();
    }

}
