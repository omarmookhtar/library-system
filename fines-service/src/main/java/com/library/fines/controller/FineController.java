package com.library.fines.controller;

import com.library.fines.dto.FineResponse;
import com.library.fines.service.FineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/fines")
@Tag(name = "Fines", description = "Member fines (5 EGP per late day)")
public class FineController {

    private final FineService service;

    public FineController(FineService service) {
        this.service = service;
    }

    @Operation(summary = "My fines (MEMBER)")
    @ApiResponse(responseCode = "200", description = "OK")
    @GetMapping("/my")
    public List<FineResponse> my() {
        return service.myFines();
    }

    @Operation(summary = "List fines (ADMIN, LIBRARIAN)",
            description = "Optional filter: /api/fines?status=UNPAID")
    @ApiResponse(responseCode = "200", description = "OK")
    @ApiResponse(responseCode = "400", description = "Unknown status")
    @GetMapping
    public List<FineResponse> list(@RequestParam(required = false) String status) {
        return service.list(status);
    }

    @Operation(summary = "Mark a fine as paid (LIBRARIAN, ADMIN)",
            description = "409 when the fine is already paid.")
    @ApiResponse(responseCode = "200", description = "Paid")
    @ApiResponse(responseCode = "404", description = "Fine not found")
    @ApiResponse(responseCode = "409", description = "Fine already paid")
    @PostMapping("/{id}/pay")
    public FineResponse pay(@PathVariable Long id) {
        return service.pay(id);
    }
}
