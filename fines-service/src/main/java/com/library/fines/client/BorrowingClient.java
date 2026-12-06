package com.library.fines.client;

import com.library.fines.dto.OverdueBorrowingResponse;
import com.library.fines.dto.PopularBookResponse;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "borrowing-service")
public interface BorrowingClient {

    @GetMapping("/internal/borrowings/overdue")
    List<OverdueBorrowingResponse> overdue();

    @GetMapping("/internal/borrowings/popular-books")
    List<PopularBookResponse> popularBooks(@RequestParam("limit") int limit);
}
