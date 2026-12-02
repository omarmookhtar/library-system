package com.library.borrowing.dto;

public record PopularBookResponse(Long bookId, String title, long borrowCount) {
}
