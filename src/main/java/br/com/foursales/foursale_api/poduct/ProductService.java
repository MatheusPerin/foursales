package br.com.foursales.foursale_api.poduct;

import static java.util.Optional.ofNullable;

import java.math.BigDecimal;
import java.util.Optional;

import br.com.foursales.foursale_api.order.product.OrderProductRepository;
import br.com.foursales.foursale_api.poduct.enums.ProductCategory;
import br.com.foursales.foursale_api.poduct.models.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import br.com.foursales.foursale_api.exceptions.ValidationException;
import lombok.RequiredArgsConstructor;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final OrderProductRepository orderProductRepository;

    public ProductModel create(ProductModel product) {
        return Optional.ofNullable(product)
            .map(ProductModel::toProduct)
            .map(r -> {
                product.setId(null);
                return save(r);
            }).map(ProductModel::fromProduct)
            .orElseThrow(() -> new ValidationException("A product-type object is required."));
    }

    public ProductModel update(ProductModel product, Long id) {
        return Optional.ofNullable(product)
            .map(ProductModel::toProduct)
            .map(r -> {
                Product p = productRepository.findById(id)
                    .orElseThrow(() -> new ValidationException("Product not found"));

                r.setId(id);
                r.setCreatedAt(p.getCreatedAt());

                return save(r);
            })
            .map(ProductModel::fromProduct)
            .orElseThrow(() -> new ValidationException("A product-type object is required."));
    }

    public Product save(Product r) {
        if (ofNullable(r.getName()).orElse("").trim().isEmpty())
            throw new ValidationException("The name is required.");

        if (ofNullable(r.getDescription()).orElse("").trim().isEmpty())
            throw new ValidationException("The description is required.");

        if (ofNullable(r.getCategory()).isEmpty())
            throw new ValidationException("The category is required.");

        if (ofNullable(r.getPrice()).orElse(new BigDecimal(0)).compareTo(new BigDecimal(0)) <= 0)
            throw new ValidationException("The price is required.");

        return productRepository.save(r);
    }

    public Page<ProductModel> searchProducts(
        String searchTerm,
        ProductCategory category,
        Double minPrice,
        Double maxPrice,
        Integer page
    ) {
        return productRepository
            .searchProductsProjection(searchTerm, category, minPrice, maxPrice, PageRequest.of(page, 10))
            .map(ProductProjection::toProductModel);
    }

    public Optional<ProductModel> findNameById(Long id) {
        return productRepository
            .findNameById(id)
            .map(ProductProjection::toProductModel);
    }

    public boolean delete(Long id) {
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new ValidationException("Product not found"));

        if (orderProductRepository.existsByProduct(product))
            throw new ValidationException("Product is being used in an order");

        productRepository.delete(product);
        return true;
    }
}
