package br.com.foursales.foursale_api.poduct;

import br.com.foursales.foursale_api.poduct.enums.ProductCategory;
import br.com.foursales.foursale_api.poduct.models.ProductProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query(
        """
        SELECT p.id as id,
               p.name as name,
               p.description as description,
               p.category as category,
               p.price as price
          FROM Product p
         WHERE (
                    :searchTerm IS NULL OR
                    LOWER(p.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR
                    LOWER(p.description) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
                )
           AND (:category IS NULL OR p.category = :category)
           AND (:minPrice IS NULL OR p.price >= :minPrice)
           AND (:maxPrice IS NULL OR p.price <= :maxPrice)
        """
    )
    Page<ProductProjection> searchProductsProjection(
        @Param("searchTerm") String searchTerm,
        @Param("category") ProductCategory category,
        @Param("minPrice") Double minPrice,
        @Param("maxPrice") Double maxPrice,
        Pageable pageable
    );

    @Query(
        """
        SELECT p.id as id,
               p.name as name
          FROM Product p
         WHERE p.id = :id
        """
    )
    Optional<ProductProjection> findNameById(Long id);
}
