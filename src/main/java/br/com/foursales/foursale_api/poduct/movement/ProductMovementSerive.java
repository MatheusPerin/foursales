package br.com.foursales.foursale_api.poduct.movement;

import br.com.foursales.foursale_api.exceptions.ValidationException;
import br.com.foursales.foursale_api.poduct.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductMovementSerive {

    private final ProductMovementRepository productMovementRepository;

    public ProductMovement create(ProductMovement productMovement) {
        Optional<ProductMovement> optional = Optional.ofNullable(productMovement);

        optional.orElseThrow(() -> new ValidationException("Product movement is required"));

        optional.map(ProductMovement::getProduct)
            .map(Product::getId)
            .orElseThrow(() -> new ValidationException("Product is required"));

        optional.map(ProductMovement::getQuantity)
            .filter(q -> q > 0)
            .orElseThrow(() -> new ValidationException("Quantity is required"));

        optional.map(ProductMovement::getType)
            .orElseThrow(() -> new ValidationException("Type is required"));

        return productMovementRepository.save(productMovement);
    }

}
