package com.library.catalog.repository;

import com.library.catalog.entity.Book;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookRepository extends JpaRepository<Book, Long> {

    Optional<Book> findByIsbn(String isbn);

    boolean existsByIsbn(String isbn);

    // One query for the search endpoint: every filter is optional (null = ignore it).
    // The cast keeps PostgreSQL happy when a parameter arrives as null.
    @Query("""
            select b from Book b
            where (cast(:title as string) is null or lower(b.title) like lower(concat('%', cast(:title as string), '%')))
              and (cast(:author as string) is null or lower(b.author) like lower(concat('%', cast(:author as string), '%')))
              and (cast(:category as string) is null or lower(b.category) = lower(cast(:category as string)))
            order by b.title
            """)
    List<Book> search(@Param("title") String title,
                      @Param("author") String author,
                      @Param("category") String category);
}
