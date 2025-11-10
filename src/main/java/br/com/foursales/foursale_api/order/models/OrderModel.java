package br.com.foursales.foursale_api.order.models;

import br.com.foursales.foursale_api.order.Order;
import br.com.foursales.foursale_api.order.enums.OrderStatus;
import br.com.foursales.foursale_api.order.enums.OrderType;
import br.com.foursales.foursale_api.order.product.models.OrderProductModel;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

import static java.util.Optional.ofNullable;

@Data
@Builder
public class OrderModel {

    private Long id;
    private String description;
    private OrderType type;
    private OrderStatus status;
    private List<OrderProductModel> products;
    private BigDecimal total;
    private String user;

    public Order toOrder() {
        return Order.builder()
            .id(id)
            .description(description)
            .type(type)
            .status(status)
            .products(ofNullable(products).map(p -> p.stream().map(OrderProductModel::toOrderProduct).toList()).orElse(null))
        .build();
    }

    public static OrderModel fromOrder(Order order) {
        return OrderModel.builder()
            .id(order.getId())
            .description(order.getDescription())
            .type(order.getType())
            .status(order.getStatus())
            .products(order.getProducts().stream().map(OrderProductModel::fromOrderProduct).toList())
            .user(order.getUser().getUsername())
        .build();
    }

    public static OrderModel fromOrderBasicInfo(Order order) {
        return OrderModel.builder()
            .id(order.getId())
            .description(order.getDescription())
            .type(order.getType())
            .status(order.getStatus())
        .build();
    }

}
