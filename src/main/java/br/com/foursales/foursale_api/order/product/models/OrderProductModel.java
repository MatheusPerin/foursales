package br.com.foursales.foursale_api.order.product.models;

import br.com.foursales.foursale_api.order.product.OrderProduct;
import br.com.foursales.foursale_api.poduct.models.ProductModel;
import lombok.Builder;
import lombok.Data;
import org.springframework.util.ObjectUtils;

import java.math.BigDecimal;
import java.util.Optional;

@Data
@Builder
public class OrderProductModel {

    private Long id;
    private ProductModel product;
    private Integer quantity;
    private BigDecimal price;

    public OrderProduct toOrderProduct() {
        return OrderProduct.builder()
            .id(id)
            .product(Optional.ofNullable(product).map(ProductModel::toProduct).orElse(null))
            .quantity(quantity)
            .price(price)
        .build();
    }

    public static OrderProductModel fromOrderProduct(OrderProduct orderProduct) {
        if (ObjectUtils.isEmpty(orderProduct)) return null;

        return OrderProductModel.builder()
            .id(orderProduct.getId())
            .product(ProductModel.fromProductBasicInfo(orderProduct.getProduct()))
            .quantity(orderProduct.getQuantity())
            .price(orderProduct.getPrice())
        .build();
    }

}
