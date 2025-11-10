package br.com.foursales.foursale_api.order.models;

import br.com.foursales.foursale_api.order.enums.OrderStatus;
import br.com.foursales.foursale_api.order.enums.OrderType;

import java.math.BigDecimal;

public interface OrderSearchProjection {

    Long getId();
    String getDescription();
    OrderStatus getStatus();
    OrderType getType();
    BigDecimal getTotal();
    String getUser();

    default OrderModel toOrderModel() {
        return OrderModel.builder()
            .id(getId())
            .description(getDescription())
            .status(getStatus())
            .type(getType())
            .total(getTotal())
            .user(getUser())
        .build();
    }

}
