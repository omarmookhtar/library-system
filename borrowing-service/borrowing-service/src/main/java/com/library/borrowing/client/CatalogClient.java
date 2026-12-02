package com.library.borrowing.client;

import com.library.borrowing.client.dto.BookDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "catalog-service")
public interface CatalogClient {

    @GetMapping("/internal/books/{id}")
    BookDto get(@PathVariable("id") Long id);

    @PostMapping("/internal/books/{id}/decrease")
    void decrease(@PathVariable("id") Long id);

    @PostMapping("/internal/books/{id}/increase")
    void increase(@PathVariable("id") Long id);
}
