package com.aneesh.rest.library.domain;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookRepository extends JpaRepository<Book, Long> {

    @EntityGraph(attributePaths = "author")
    java.util.Optional<Book> findWithAuthorById(Long id);

    boolean existsByIsbn(String isbn);

    // Derived query: Spring Data builds the SQL from the method name.
    List<Book> findByAuthorIdOrderByPublishedYearAsc(Long authorId);

    // Fetch the author in the same SQL statement to avoid the N+1 problem.
    @EntityGraph(attributePaths = "author")
    @Query("""
            select b from Book b
            where (:title is null or lower(b.title) like lower(concat('%', cast(:title as string), '%')))
              and (:authorId is null or b.author.id = :authorId)
              and (:maxPrice is null or b.price <= :maxPrice)
            """)
    Page<Book> search(@Param("title") String title,
                      @Param("authorId") Long authorId,
                      @Param("maxPrice") BigDecimal maxPrice,
                      Pageable pageable);
}
