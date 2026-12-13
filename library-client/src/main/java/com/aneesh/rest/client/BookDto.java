package com.aneesh.rest.client;

import java.math.BigDecimal;

public record BookDto(Long id, String title, String isbn, BigDecimal price, int publishedYear, Long authorId) {
}
