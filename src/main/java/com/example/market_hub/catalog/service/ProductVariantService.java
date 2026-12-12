package com.example.market_hub.catalog.service;


import com.example.market_hub.catalog.dto.productVariant.CreateProductVariantRequest;
import com.example.market_hub.catalog.dto.productVariant.ProductVariantResponse;
import com.example.market_hub.catalog.dto.productVariant.UpdateProductVariantRequest;
import com.example.market_hub.catalog.entity.Product;
import com.example.market_hub.catalog.entity.ProductVariant;
import com.example.market_hub.catalog.mapper.ProductVariantMapper;
import com.example.market_hub.catalog.repository.ProductRepository;
import com.example.market_hub.catalog.repository.ProductVariantRepository;
import com.example.market_hub.core.exception.ResourceNotFoundException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductVariantService {

    private final ProductRepository productRepository;
    private final ProductVariantMapper productVariantMapper;
    private final ProductVariantRepository productVariantRepository;

    public ProductVariantResponse create(CreateProductVariantRequest createProductVariantRequest) {

        Product product = productRepository.findById(createProductVariantRequest.productId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Product with id %d not found", createProductVariantRequest.productId())
                ));

        ProductVariant productVariant = ProductVariant.builder()
                .color(createProductVariantRequest.color())
                .size(createProductVariantRequest.size())
                .product(product)
                .build();

        ProductVariant savedProductVariant = productVariantRepository.save(productVariant);
        log.info("Product variant with id {} saved successfully", savedProductVariant.getId());
        return productVariantMapper.toProductVariantResponse(savedProductVariant);
    }

    public ProductVariantResponse update(Long productVariantId, UpdateProductVariantRequest updateProductVariantRequest) {

        ProductVariant productVariant = productVariantRepository.findById(productVariantId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Product variant with id %d not found", productVariantId)
                ));

        if(updateProductVariantRequest.color() != null) {
            productVariant.setColor(updateProductVariantRequest.color());
        }

        if(updateProductVariantRequest.size() != null) {
            productVariant.setSize(updateProductVariantRequest.size());
        }

        ProductVariant updatedProductVariant = productVariantRepository.save(productVariant);
        log.info("Product variant with id {} updated successfully", updatedProductVariant.getId());
        return productVariantMapper.toProductVariantResponse(productVariant);
    }

    public void delete(Long productVariantId) {

        ProductVariant productVariant = productVariantRepository.findById(productVariantId)
                .orElseThrow(() -> new ResourceNotFoundException(
                   String.format("Product variant with id %d not found", productVariantId)
                ));

        productVariantRepository.delete(productVariant);
        log.info("Product variant with id {} deleted successfully", productVariantId);
    }

    public ProductVariantResponse getById(Long productVariantId) {
        ProductVariant productVariant = productVariantRepository.findById(productVariantId)
                .orElseThrow(() -> new EntityNotFoundException(
                        String.format("Product variant with id %d not found", productVariantId)
                ));
        return productVariantMapper.toProductVariantResponse(productVariant);
    }

}
