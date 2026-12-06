package com.library.catalog.service;

import com.library.catalog.aspects.LogExecutionTime;
import com.library.catalog.common.ApiException;
import com.library.catalog.dto.BookRequest;
import com.library.catalog.dto.BookResponse;
import com.library.catalog.entity.Book;
import com.library.catalog.repository.BookRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookService {

    private final BookRepository repo;

    public BookService(BookRepository repo) {
        this.repo = repo;
    }

    public List<BookResponse> search(String title, String author, String category) {
        return repo.search(blankToNull(title), blankToNull(author), blankToNull(category))
                .stream()
                .map(BookResponse::from)
                .toList();
    }

    public BookResponse get(Long id) {
        return BookResponse.from(find(id));
    }

    @Transactional
    public BookResponse create(BookRequest request) {
        String isbn = request.isbn().trim();
        if (repo.existsByIsbn(isbn)) {                      // BR-8
            throw ApiException.conflict("A book with ISBN " + isbn + " already exists");
        }
        Book book = Book.builder()
                .isbn(isbn)
                .title(request.title().trim())
                .author(request.author().trim())
                .category(blankToNull(request.category()))
                .totalCopies(request.totalCopies())
                .copiesAvailable(request.totalCopies())     // a new book has all its copies on the shelf
                .price(request.price())
                .build();
        return BookResponse.from(repo.save(book));
    }

    @Transactional
    public BookResponse update(Long id, BookRequest request) {
        Book book = find(id);
        String isbn = request.isbn().trim();
        if (!isbn.equals(book.getIsbn()) && repo.existsByIsbn(isbn)) {   // BR-8
            throw ApiException.conflict("A book with ISBN " + isbn + " already exists");
        }
        // Keep the borrowed copies as they are: only the free ones move when totalCopies changes.
        int borrowed = book.getTotalCopies() - book.getCopiesAvailable();
        int newAvailable = request.totalCopies() - borrowed;
        if (newAvailable < 0) {                             // BR-10
            throw ApiException.conflict("totalCopies cannot be less than the " + borrowed + " borrowed copies");
        }
        book.setIsbn(isbn);
        book.setTitle(request.title().trim());
        book.setAuthor(request.author().trim());
        book.setCategory(blankToNull(request.category()));
        book.setTotalCopies(request.totalCopies());
        book.setCopiesAvailable(newAvailable);
        book.setPrice(request.price());
        return BookResponse.from(repo.save(book));
    }

    @Transactional
    public void delete(Long id) {
        Book book = find(id);
        if (book.getCopiesAvailable() < book.getTotalCopies()) {         // BR-9
            throw ApiException.conflict("Book has borrowed copies and cannot be deleted");
        }
        repo.delete(book);
    }

    /** Called by borrowing-service when a member borrows a copy (internal endpoint). */
    @Transactional
    @LogExecutionTime
    public void decreaseAvailable(Long id) {
        Book book = find(id);
        if (book.getCopiesAvailable() <= 0) {                            // BR-2 / BR-10
            throw ApiException.conflict("No copies available for book " + id);
        }
        book.setCopiesAvailable(book.getCopiesAvailable() - 1);
        repo.save(book);
    }

    /** Called by borrowing-service when a copy comes back. */
    @Transactional
    @LogExecutionTime
    public void increaseAvailable(Long id) {
        Book book = find(id);
        if (book.getCopiesAvailable() >= book.getTotalCopies()) {        // BR-10
            throw ApiException.conflict("All copies of book " + id + " are already available");
        }
        book.setCopiesAvailable(book.getCopiesAvailable() + 1);
        repo.save(book);
    }

    private Book find(Long id) {
        return repo.findById(id).orElseThrow(() -> ApiException.notFound("Book " + id + " not found"));
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
