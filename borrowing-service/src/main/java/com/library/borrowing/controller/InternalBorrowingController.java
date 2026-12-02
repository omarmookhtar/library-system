package com.library.borrowing.controller;

import com.library.borrowing.dto.BorrowingResponse;
import com.library.borrowing.dto.PopularBookResponse;
import com.library.borrowing.service.BorrowingService;
import io.swagger.v3.oas.annotations.Hidden;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@Hidden
@RestController
@RequestMapping("/internal/borrowings")
public class InternalBorrowingController {

    private final BorrowingService service;

    public InternalBorrowingController(BorrowingService service) {
        this.service = service;
    }

    @GetMapping("/overdue")
    public List<BorrowingResponse> overdue() {
        return service.overdue();
    }

    @GetMapping("/popular-books")
    public List<PopularBookResponse> popularBooks(@RequestParam(defaultValue = "5") int limit) {
        return service.popularBooks(limit);
    }
}
