package br.com.foursales.foursale_api.poduct.movement;

import br.com.foursales.foursale_api.poduct.movement.models.ProductBalanceProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductMovementRepository extends JpaRepository<ProductMovement, Long> {

    @Query(
        """
        SELECT p.id as productId,
               p.name as productName,
               COALESCE(SUM(
                  CASE
                     WHEN pm.type = 'INBOUND' THEN pm.quantity
                     ELSE -pm.quantity
                  END
               ), 0) as balance
          FROM ProductMovement pm
          JOIN pm.product p
         WHERE p.id = :productId
         GROUP BY p.id, p.name
        """)
    Optional<ProductBalanceProjection> findProductBalance(@Param("productId") Long productId);
}
