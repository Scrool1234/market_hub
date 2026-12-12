package com.example.market_hub.admin.catalog;

import com.example.market_hub.catalog.dto.productVariant.CreateProductVariantRequest;
import com.example.market_hub.catalog.dto.productVariant.ProductVariantResponse;
import com.example.market_hub.catalog.dto.productVariant.UpdateProductVariantRequest;
import com.example.market_hub.catalog.service.ProductVariantService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/admin/product-variants")
@RequiredArgsConstructor
public class AdminProductVariantController {

    private final ProductVariantService productVariantService;

    @PostMapping
    public ResponseEntity<ProductVariantResponse> create(@RequestBody @Valid CreateProductVariantRequest createProductVariantRequest) {
        return ResponseEntity.ok(productVariantService.create(createProductVariantRequest));
    }

    @PatchMapping("/{productVariantId}")
    public ResponseEntity<ProductVariantResponse> update(@RequestBody @Valid UpdateProductVariantRequest updateProductVariantRequest,
                                                         @PathVariable Long productVariantId) {
        return ResponseEntity.ok(productVariantService.update(productVariantId, updateProductVariantRequest));
    }

    @DeleteMapping("/{productVariantId}")
    public ResponseEntity<Void> delete(@PathVariable Long productVariantId) {
        productVariantService.delete(productVariantId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{productVariantId}")
    public ResponseEntity<ProductVariantResponse> getById(@PathVariable Long productVariantId) {
        return ResponseEntity.ok(productVariantService.getById(productVariantId));
    }


}
