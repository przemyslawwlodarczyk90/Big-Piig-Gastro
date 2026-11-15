package com.example.projektsklep.model.dto;

import lombok.Builder;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Builder
public record ProducerDTO(
        Long id,
        @NotBlank
        @Size(min = 2, max = 50, message = "Nazwa musi zawierać od 2 do 50 znaków")
        String name
) {}