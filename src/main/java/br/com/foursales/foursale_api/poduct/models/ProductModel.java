package br.com.foursales.foursale_api.poduct.models;

import br.com.foursales.foursale_api.poduct.Product;
import br.com.foursales.foursale_api.poduct.enums.ProductCategory;
import lombok.Builder;
import lombok.Data;
import org.springframework.util.ObjectUtils;

import java.math.BigDecimal;

@Data
@Builder
public class ProductModel {

    private Long id;
    private String name;
    private String description;
    private ProductCategory category;
    private BigDecimal price;

    public Product toProduct() {
        return Product.builder()
            .id(id)
            .name(name)
            .description(description)
            .category(category)
            .price(price)
        .build();
    }

    public static ProductModel fromProductBasicInfo(Product product) {
        if (ObjectUtils.isEmpty(product)) return null;

        return ProductModel.builder()
            .id(product.getId())
            .name(product.getName())
        .build();
    }

    public static ProductModel fromProduct(Product product) {
        if (ObjectUtils.isEmpty(product)) return null;

        return ProductModel.builder()
            .id(product.getId())
            .name(product.getName())
            .description(product.getDescription())
            .category(product.getCategory())
            .price(product.getPrice())
        .build();
    }

}
