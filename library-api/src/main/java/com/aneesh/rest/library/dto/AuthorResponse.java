package com.aneesh.rest.library.dto;

import com.aneesh.rest.library.domain.Author;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonPropertyOrder({"id", "name", "email"})
public record AuthorResponse(Long id, String name, String email) {

    public static AuthorResponse from(Author a) {
        return new AuthorResponse(a.getId(), a.getName(), a.getEmail());
    }
}
