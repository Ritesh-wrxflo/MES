package com.mes.warehouse.controller;

import com.mes.warehouse.entity.Product;
import com.mes.warehouse.entity.StockStatus;
import com.mes.warehouse.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/warehouse/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductRepository productRepository;

    @GetMapping
    public Page<Product> getAllProducts(Pageable pageable) {
        return productRepository.findAll(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        return productRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/code/{productCode}")
    public ResponseEntity<Product> getProductByCode(@PathVariable String productCode) {
        return productRepository.findByProductCode(productCode)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/location/{location}")
    public List<Product> getProductsByLocation(@PathVariable String location) {
        return productRepository.findByWarehouseLocation(location);
    }

    @GetMapping("/reorder")
    public List<Product> getProductsNeedingReorder() {
        return productRepository.findProductsNeedingReorder();
    }

    @PostMapping
    public Product createProduct(@RequestBody Product product) {
        product.setStockStatus(StockStatus.IN_STOCK);
        return productRepository.save(product);
    }

    @PutMapping("/{id}/adjust-stock")
    public ResponseEntity<Product> adjustStock(@PathVariable Long id,
            @RequestParam Integer adjustment) {
        return productRepository.findById(id)
                .map(product -> {
                    int newQuantity = product.getQuantityOnHand() + adjustment;
                    product.setQuantityOnHand(newQuantity);

                    if (newQuantity <= 0) {
                        product.setStockStatus(StockStatus.OUT_OF_STOCK);
                    } else if (newQuantity < product.getReorderPoint()) {
                        product.setStockStatus(StockStatus.LOW_STOCK);
                    } else {
                        product.setStockStatus(StockStatus.IN_STOCK);
                    }

                    return ResponseEntity.ok(productRepository.save(product));
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
