package com.aneesh.rest.library;

import static org.assertj.core.api.Assertions.assertThat;

import com.aneesh.rest.library.domain.*;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.PageRequest;

@DataJpaTest
class BookRepositoryTest {

    @Autowired
    BookRepository books;

    @Autowired
    AuthorRepository authors;

    @Test
    void flywayMigrationsLoadSeedData() {
        assertThat(books.count()).isEqualTo(3);
    }

    @Test
    void searchByMaxPrice() {
        var page = books.search(null, null, new BigDecimal("30.00"), PageRequest.of(0, 10));
        assertThat(page.getContent()).extracting(Book::getTitle)
                .containsExactlyInAnyOrder("Notes on the Analytical Engine", "Computing Machinery");
    }

    @Test
    void derivedQueryOrdersByYear() {
        Author ada = authors.findAll().get(0);
        assertThat(books.findByAuthorIdOrderByPublishedYearAsc(ada.getId())).hasSize(1);
    }
}
