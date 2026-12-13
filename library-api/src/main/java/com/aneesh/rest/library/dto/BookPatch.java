package com.aneesh.rest.library.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** Partial update: only the fields that are present are changed. */
public record BookPatch(
        @Size(min = 1, max = 200) String title,
        @DecimalMin("0.01") BigDecimal price) {
}
