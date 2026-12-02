package com.library.borrowing.entity;

public enum BorrowingStatus {
    ACTIVE,     // still with the member, due date not passed
    OVERDUE,    // still with the member, due date passed
    RETURNED
}
