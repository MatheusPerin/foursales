package br.com.foursales.foursale_api.order;

import br.com.foursales.foursale_api.exceptions.ValidationException;
import br.com.foursales.foursale_api.order.enums.OrderStatus;
import br.com.foursales.foursale_api.order.enums.OrderType;
import br.com.foursales.foursale_api.order.models.OrderModel;
import br.com.foursales.foursale_api.order.models.OrderSearchProjection;
import br.com.foursales.foursale_api.order.product.OrderProduct;
import br.com.foursales.foursale_api.poduct.Product;
import br.com.foursales.foursale_api.poduct.ProductRepository;
import br.com.foursales.foursale_api.poduct.movement.ProductMovement;
import br.com.foursales.foursale_api.poduct.movement.ProductMovementRepository;
import br.com.foursales.foursale_api.poduct.movement.ProductMovementSerive;
import br.com.foursales.foursale_api.poduct.movement.enums.ProductMovementType;
import br.com.foursales.foursale_api.poduct.movement.models.ProductBalanceProjection;
import br.com.foursales.foursale_api.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.stream.Collectors;

import static java.util.Optional.ofNullable;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductMovementSerive productMovementSerive;
    private final ProductMovementRepository productMovementRepository;
    private final ProductRepository productRepository;

    @Transactional
    public OrderModel create(OrderModel order, OrderType type, User user) {
        return Optional.ofNullable(order)
            .map(OrderModel::toOrder)
            .map(o -> {
                o.setStatus(OrderStatus.PENDING);
                o.setType(type);
                o.setUser(user);

                return save(o);
            }).map(OrderModel::fromOrder)
            .orElseThrow(() -> new ValidationException("A order-type object is required."));
    }

    private Order save(Order order) {
        if (ofNullable(order.getDescription()).orElse("").isEmpty())
            throw new ValidationException("Description is required");

        if (order.getProducts().isEmpty())
            throw new ValidationException("Order must have at least one product");

        order.getProducts().forEach(orderProduct -> processProduct(orderProduct, order));

        return orderRepository.save(order);
    }

    public void processProduct(OrderProduct orderProduct, Order order) {
        orderProduct.setOrder(order);

        Optional.ofNullable(orderProduct.getProduct())
                .map(Product::getId)
                .orElseThrow(() -> new ValidationException("Product is required"));

        Optional.ofNullable(orderProduct.getQuantity())
                .filter(q -> q > 0)
                .orElseThrow(() -> new ValidationException("Quantity is required"));

        Product product = productRepository
                .findById(orderProduct.getProduct().getId())
                .orElseThrow(() -> new ValidationException("Product not found"));

        if (OrderType.INBOUND.equals(order.getType())) {
            Optional.ofNullable(orderProduct.getPrice())
                    .filter(p -> p.compareTo(new BigDecimal(0)) > 0)
                    .orElseThrow(() -> new ValidationException("Price is required"));
        } else {
            orderProduct.setPrice(product.getPrice());
            orderProduct.getProduct().setName(product.getName());
        }
    }

    public OrderModel approveInboundOrder(Long id, User user) {
        return Optional.of(baseFinished(id, user))
            .map(order -> {
                if (order.getType() != OrderType.INBOUND)
                    throw new ValidationException("Order type must be INBOUND");

                if (order.getUser().getId().equals(user.getId()))
                    throw new ValidationException("It is not possible to approve a self-order.");

                return saveAndMovementProducts(order, ProductMovementType.INBOUND);
            }).map(OrderModel::fromOrderBasicInfo)
            .orElseThrow();
    }

    private Order baseFinished(Long id, User user) {
        final Order order = orderRepository.findById(id)
            .orElseThrow(() -> new ValidationException("Order not found"));

        if (order.getStatus() != OrderStatus.PENDING)
            throw new ValidationException("Order status must be PENDING");

        order.setStatus(OrderStatus.FINISHED);
        order.setFinishedDate(LocalDate.now());
        return order;
    }

    public OrderModel paymentOutbound(Long id, User user) {
        return Optional.of(baseFinished(id, user))
            .map(order -> {
                if (order.getType() != OrderType.OUTBOUND)
                    throw new ValidationException("Order type must be OUTBOUND");

                if (!order.getUser().getId().equals(user.getId()))
                    throw new ValidationException("It is not possible to pay for this order.");

                final String messageNotEnoughStock = getMessageNotEnoughStock(order);

                if (!messageNotEnoughStock.isEmpty()) {
                    cacel(order);
                    throw new ValidationException("The order will be automatically cancelled because the products are currently out of stock. Out-of-stock products: " + messageNotEnoughStock);
                }

                return saveAndMovementProducts(order, ProductMovementType.OUTBOUND);
            }).map(OrderModel::fromOrderBasicInfo)
            .orElseThrow();
    }

    private String getMessageNotEnoughStock(Order order) {
        return order.getProducts()
            .stream()
            .map(orderProduct -> {
                final Optional<ProductBalanceProjection> productBalance = productMovementRepository.findProductBalance(orderProduct.getProduct().getId());

                if (productBalance.isEmpty())
                    throw new ValidationException("Product not found");

                if (productBalance.get().getBalance() < orderProduct.getQuantity())
                    return productBalance.get().getProductName();

                return "";
            }).filter(productName -> !productName.isEmpty())
            .collect(Collectors.joining(", "));
    }

    @Transactional
    public void cacel(Order order) {
        order.setStatus(OrderStatus.CANCELED);
        orderRepository.save(order);
    }

    @Transactional
    private Order saveAndMovementProducts(Order order, ProductMovementType movement) {
        Order savedOrder = orderRepository.save(order);

        savedOrder.getProducts().forEach(orderProduct ->
            productMovementSerive.create(
                ProductMovement.builder()
                    .product(orderProduct.getProduct())
                    .quantity(orderProduct.getQuantity())
                    .type(movement)
                .build()
            )
        );

        return savedOrder;
    }

    public Page<OrderModel> searchOrders(User user, String description, OrderStatus status, Integer page) {
        return orderRepository
            .searchOrders(user, description, status, PageRequest.of(page, 10))
            .map(OrderSearchProjection::toOrderModel);
    }

    public OrderModel update(OrderModel order, User user, Long id) {
        return Optional.ofNullable(order)
            .map(OrderModel::toOrder)
            .map(o -> {
                Order dbOrder = orderRepository.findById(id).orElseThrow(() -> new ValidationException("Order not found"));

                if (!user.getId().equals(dbOrder.getUser().getId()))
                    throw new ValidationException("You are only allowed to update your orders.");

                if (!dbOrder.getStatus().equals(OrderStatus.PENDING))
                    throw new ValidationException("Only pending orders can be updated.");

                o.setId(dbOrder.getId());
                o.setType(dbOrder.getType());
                o.setStatus(dbOrder.getStatus());
                o.setUser(user);
                o.setCreatedAt(dbOrder.getCreatedAt());

                return save(o);
            }).map(OrderModel::fromOrder)
            .orElseThrow(() -> new ValidationException("A order-type object is required."));
    }

    public Boolean delete(Long id, User user) {
        return orderRepository
            .findById(id)
            .map(order -> {
                if (!user.getId().equals(order.getUser().getId()))
                    throw new ValidationException("You are only allowed to delete your orders.");

                if (!order.getStatus().equals(OrderStatus.PENDING))
                    throw new ValidationException("Only pending orders can be deleted.");

                orderRepository.delete(order);
                return true;
            })
            .orElseThrow(() -> new ValidationException("Order not found"));
    }

    public OrderModel findById(Long id, User user) {
        return orderRepository
            .findById(id)
            .map(order -> {
                final Boolean anotherUser = !user.getId().equals(order.getUser().getId());
                final Boolean notForApproval = !(order.getType() == OrderType.INBOUND && order.getStatus() == OrderStatus.PENDING);

                if (anotherUser && notForApproval)
                    throw new ValidationException("You cannot access this order.");

                return OrderModel.fromOrder(order);
            })
            .orElseThrow(() -> new ValidationException("Order not found"));
    }
}
