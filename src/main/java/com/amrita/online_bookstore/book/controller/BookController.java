
package com.amrita.online_bookstore.book.controller;

import com.amrita.online_bookstore.book.entity.Book;
import com.amrita.online_bookstore.book.service.BookService;
import com.amrita.online_bookstore.book.dto.BookRequest;
import com.amrita.online_bookstore.book.dto.BookResponse;
import com.amrita.online_bookstore.exception.ResourceNotFoundException;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    // 1. Add a new book
    @PostMapping
    public ResponseEntity<BookResponse> addBook(
            @Valid @RequestBody BookRequest request) {

        Book book = new Book(
                request.title(),
                request.author(),
                request.price(),
                request.description()
        );

        book.setStock(request.stock());

        Book savedBook = bookService.addBook(book);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(convertToResponse(savedBook));
    }

    // 2. Get all books
    @GetMapping
    public ResponseEntity<List<BookResponse>> getAllBooks() {

        List<BookResponse> books = bookService.getAllBooks()
                .stream()
                .map(this::convertToResponse)
                .toList();

        return ResponseEntity.ok(books);
    }

    // 3. Get book by ID
    @GetMapping("/{id}")
    public ResponseEntity<BookResponse> getBookById(
            @PathVariable Long id) {

        Book book = bookService.getBookById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Book not found with ID: " + id
                        )
                );

        return ResponseEntity.ok(convertToResponse(book));
    }

    // 4. Update book by ID
    @PutMapping("/{id}")
    public ResponseEntity<BookResponse> updateBook(
            @PathVariable Long id,
            @Valid @RequestBody BookRequest request) {

        Book existingBook = bookService.getBookById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Book not found with ID: " + id
                        )
                );

        existingBook.setTitle(request.title());
        existingBook.setAuthor(request.author());
        existingBook.setPrice(request.price());
        existingBook.setDescription(request.description());
        existingBook.setStock(request.stock());

        Book updatedBook = bookService.addBook(existingBook);

        return ResponseEntity.ok(convertToResponse(updatedBook));
    }

    // 5. Delete book by ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(
            @PathVariable Long id) {

        if (bookService.getBookById(id).isEmpty()) {
            throw new ResourceNotFoundException(
                    "Book not found with ID: " + id
            );
        }

        bookService.deleteBook(id);

        return ResponseEntity.noContent().build();
    }

    // Convert Entity to Response DTO
    private BookResponse convertToResponse(Book book) {

        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getPrice(),
                book.getDescription(),
                book.getStock()
        );
    }
}
