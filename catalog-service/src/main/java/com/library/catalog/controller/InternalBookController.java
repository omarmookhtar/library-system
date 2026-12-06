package com.library.catalog.controller;

import com.library.catalog.dto.BookResponse;
import com.library.catalog.service.BookService;
import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.web.bind.annotation.*;

@Hidden
@RestController
@RequestMapping("/internal/books")
public class InternalBookController {

    private final BookService service;

    public InternalBookController(BookService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    public BookResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping("/{id}/decrease")
    public void decrease(@PathVariable Long id) {
        service.decreaseAvailable(id);
    }

    @PostMapping("/{id}/increase")
    public void increase(@PathVariable Long id) {
        service.increaseAvailable(id);
    }
}
