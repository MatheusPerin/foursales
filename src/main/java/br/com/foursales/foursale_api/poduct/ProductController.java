package br.com.foursales.foursale_api.poduct;

import br.com.foursales.foursale_api.poduct.enums.ProductCategory;
import br.com.foursales.foursale_api.poduct.models.ProductModel;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ProductModel> create(@RequestBody ProductModel request) {
        return ResponseEntity.ok(productService.create(request));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<ProductModel> update(@RequestBody ProductModel request, @PathVariable Long id) {
        return ResponseEntity.ok(productService.update(request, id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Boolean> delete(@PathVariable Long id) {
        return ResponseEntity.ok(productService.delete(id));
    }

    @GetMapping("/categories")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductCategory[]> categories() {
        return ResponseEntity.ok(ProductCategory.values());
    }

    @PreAuthorize("hasRole('PUBLIC')")
    @GetMapping("/search")
    public ResponseEntity<Page<ProductModel>> search(
        @RequestParam(required = false) String searchTerm,
        @RequestParam(required = false) ProductCategory category,
        @RequestParam(required = false) Double minPrice,
        @RequestParam(required = false) Double maxPrice,
        @RequestParam Integer page
    ) {
        return ResponseEntity.ok(productService.searchProducts(searchTerm, category, minPrice, maxPrice, page));
    }

}
