package com.library.fines.controller;

import com.library.fines.dto.CalculateFineRequest;
import com.library.fines.dto.FineResponse;
import com.library.fines.dto.UnpaidTotalResponse;
import com.library.fines.service.FineService;
import io.swagger.v3.oas.annotations.Hidden;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@Hidden
@RestController
@RequestMapping("/internal/fines")
public class InternalFineController {

    private final FineService service;

    public InternalFineController(FineService service) {
        this.service = service;
    }

    @PostMapping("/calculate")
    public FineResponse calculate(@Valid @RequestBody CalculateFineRequest request) {
        return service.calculate(request);
    }

    @GetMapping("/member/{memberId}/unpaid-total")
    public UnpaidTotalResponse unpaidTotal(@PathVariable Long memberId) {
        return new UnpaidTotalResponse(memberId, service.unpaidTotal(memberId));
    }
}
