package com.aneesh.rest.library.dto;

import com.aneesh.rest.library.validation.ValidIsbn;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record BookRequest(
        @NotBlank @Size(max = 200) String title,
        @NotBlank @ValidIsbn String isbn,
        @NotNull @DecimalMin("0.01") BigDecimal price,
        @Min(1450) @Max(2100) int publishedYear,
        @NotNull Long authorId) {
}
