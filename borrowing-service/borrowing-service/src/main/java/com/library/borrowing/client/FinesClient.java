package com.library.borrowing.client;

import com.library.borrowing.client.dto.CalculateFineRequest;
import com.library.borrowing.client.dto.FineDto;
import com.library.borrowing.client.dto.UnpaidTotalResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "fines-service")
public interface FinesClient {

    @GetMapping("/internal/fines/member/{memberId}/unpaid-total")
    UnpaidTotalResponse unpaidTotal(@PathVariable("memberId") Long memberId);

    @PostMapping("/internal/fines/calculate")
    FineDto calculate(@RequestBody CalculateFineRequest request);
}
