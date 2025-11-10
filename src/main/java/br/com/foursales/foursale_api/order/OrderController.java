package br.com.foursales.foursale_api.order;

import br.com.foursales.foursale_api.order.enums.OrderStatus;
import br.com.foursales.foursale_api.order.enums.OrderType;
import br.com.foursales.foursale_api.order.models.OrderModel;
import br.com.foursales.foursale_api.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<OrderModel> findById(@PathVariable Long id) {
        final User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        return ResponseEntity.ok(orderService.findById(id, user));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<OrderModel> update(@RequestBody OrderModel orderModel, @PathVariable Long id) {
        final User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        return ResponseEntity.ok(orderService.update(orderModel, user, id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Boolean> delete(@PathVariable Long id) {
        final User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        return ResponseEntity.ok(orderService.delete(id, user));
    }

    @PostMapping("/inbound")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<OrderModel> createInboundOrder(@RequestBody OrderModel orderModel) {
        final User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        return ResponseEntity.ok(orderService.create(orderModel, OrderType.INBOUND, user));
    }

    @GetMapping("/inbound/approve/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<OrderModel> approveInboundOrder(@PathVariable Long id) {
        final User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        return ResponseEntity.ok(orderService.approveInboundOrder(id, user));
    }

    @PostMapping("/outbound")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<OrderModel> createOutboundOrder(@RequestBody OrderModel orderModel) {
        final User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        return ResponseEntity.ok(orderService.create(orderModel, OrderType.OUTBOUND, user));
    }

    @GetMapping("/outbound/payment/{id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<OrderModel> paymentOutboundOrder(@PathVariable Long id) {
        final User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        return ResponseEntity.ok(orderService.paymentOutbound(id, user));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Page<OrderModel>> getMyOrders(
        @RequestParam(required = false) String description,
        @RequestParam(required = false) OrderStatus status,
        @RequestParam Integer page
    ) {
        final User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        return ResponseEntity.ok(orderService.searchOrders(user, description, status, page));
    }

}
