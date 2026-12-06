package com.library.catalog.dto;

import com.library.catalog.entity.Book;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record BookResponse(Long id, String isbn, String title, String author, String category,
                           Integer totalCopies, Integer copiesAvailable, BigDecimal price,
                           LocalDateTime createdAt) {

    public static BookResponse from(Book book) {
        return new BookResponse(book.getId(), book.getIsbn(), book.getTitle(), book.getAuthor(),
                book.getCategory(), book.getTotalCopies(), book.getCopiesAvailable(),
                book.getPrice(), book.getCreatedAt());
    }
}
