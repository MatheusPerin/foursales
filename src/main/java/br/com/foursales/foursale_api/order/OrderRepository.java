package br.com.foursales.foursale_api.order;

import br.com.foursales.foursale_api.order.enums.OrderStatus;
import br.com.foursales.foursale_api.order.models.OrderSearchProjection;
import br.com.foursales.foursale_api.user.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUser(User user);

    @Query(
        """
        SELECT o.id as id,
               o.description as description,
               o.status as status,
               o.type as type,
               u.username as user,
               COALESCE(SUM(op.quantity * p.price), 0) as total
          FROM Order o
          LEFT JOIN o.products op
          LEFT JOIN op.product p
         INNER JOIN o.user u
         WHERE (o.user = :user OR (o.status = OrderStatus.PENDING AND o.type = OrderType.INBOUND))
           AND (:description IS NULL OR LOWER(o.description) LIKE LOWER(CONCAT('%', :description, '%')))
           AND (:status IS NULL OR o.status = :status)
         GROUP BY o.id, o.description, o.status, o.type
        """
    )
    Page<OrderSearchProjection> searchOrders(User user, String description, OrderStatus status, Pageable pageable);

}
