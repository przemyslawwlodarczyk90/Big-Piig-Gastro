package com.example.projektsklep.model.dto;

import com.example.projektsklep.model.enums.ProductType;
import lombok.Builder;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;
@Builder
public record ProductDTO(
        Long id,
        Long authorId,
        Long categoryId,
        @NotBlank
        String title,
        @NotBlank
        String description,
        String miniature,
        @NotNull
        @Min(value = 0, message = "Cena musi być większa lub równa 0")
        BigDecimal price,
        @NotNull
        ProductType productType,
        Integer quantity
) {

}