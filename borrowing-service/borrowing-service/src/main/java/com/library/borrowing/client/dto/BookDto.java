package com.library.borrowing.client.dto;

public record BookDto(Long id, String isbn, String title, String author,
                      Integer totalCopies, Integer copiesAvailable) {
}
