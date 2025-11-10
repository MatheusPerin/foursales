package br.com.foursales.foursale_api.order.product;

import br.com.foursales.foursale_api.poduct.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderProductRepository extends JpaRepository<OrderProduct, Long> {

    boolean existsByProduct(Product product);

}
