package com.example.market_hub.catalog.entity;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@Entity
@Builder
@Table(
        name = "product_variants",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"product_id", "color", "size"}
        )
)
@NoArgsConstructor
@AllArgsConstructor
public class ProductVariant {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "size", nullable = false)
    private String size;

    @Column(name = "color", nullable = false)
    private String color;

    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

}
