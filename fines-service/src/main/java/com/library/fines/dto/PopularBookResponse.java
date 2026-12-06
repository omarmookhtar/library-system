package com.library.fines.dto;

public record PopularBookResponse(Long bookId, String title, long borrowCount) {
}
