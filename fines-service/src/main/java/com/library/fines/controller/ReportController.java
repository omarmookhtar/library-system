package com.library.fines.controller;

import com.library.fines.dto.FineSummaryResponse;
import com.library.fines.dto.OverdueBorrowingResponse;
import com.library.fines.dto.PopularBookResponse;
import com.library.fines.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports")
@Tag(name = "Reports", description = "Overdue, popular books and summary reports")
public class ReportController {

    private final ReportService service;

    public ReportController(ReportService service) {
        this.service = service;
    }

    @Operation(summary = "Overdue borrowings (ADMIN, LIBRARIAN)",
            description = "Read from borrowing-service through Feign, with the number of late days per row.")
    @ApiResponse(responseCode = "200", description = "OK")
    @ApiResponse(responseCode = "503", description = "borrowing-service is not reachable")
    @GetMapping("/overdue")
    public List<OverdueBorrowingResponse> overdue() {
        return service.overdue();
    }

    @Operation(summary = "Most borrowed books (ADMIN)",
            description = "Optional limit, default 5: /api/reports/popular-books?limit=5")
    @ApiResponse(responseCode = "200", description = "OK")
    @GetMapping("/popular-books")
    public List<PopularBookResponse> popularBooks(@RequestParam(defaultValue = "5") int limit) {
        return service.popularBooks(limit);
    }

    @Operation(summary = "Dashboard numbers (ADMIN)",
            description = "Total fines, unpaid and paid amounts, and how many borrowings are late today.")
    @ApiResponse(responseCode = "200", description = "OK")
    @GetMapping("/summary")
    public FineSummaryResponse summary() {
        return service.summary();
    }
}
