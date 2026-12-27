
package com.amrita.online_bookstore.book.service;

import com.amrita.online_bookstore.book.entity.Book;
import com.amrita.online_bookstore.book.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    private Book book;

    @BeforeEach
    void setUp() {
        book = mock(Book.class);
    }

    @Test
    void addBook_ShouldReturnSavedBook() {
        when(bookRepository.save(book)).thenReturn(book);

        Book result = bookService.addBook(book);

        assertNotNull(result);
        assertSame(book, result);
        verify(bookRepository).save(book);
    }

    @Test
    void getAllBooks_ShouldReturnAllBooks() {
        List<Book> books = List.of(book);

        when(bookRepository.findAll()).thenReturn(books);

        List<Book> result = bookService.getAllBooks();

        assertEquals(1, result.size());
        assertSame(book, result.get(0));
        verify(bookRepository).findAll();
    }

    @Test
    void getBookById_WhenBookExists_ShouldReturnBook() {
        Long bookId = 1L;

        when(bookRepository.findById(bookId))
                .thenReturn(Optional.of(book));

        Optional<Book> result = bookService.getBookById(bookId);

        assertTrue(result.isPresent());
        assertSame(book, result.get());
        verify(bookRepository).findById(bookId);
    }

    @Test
    void getBookById_WhenBookDoesNotExist_ShouldReturnEmpty() {
        Long bookId = 99L;

        when(bookRepository.findById(bookId))
                .thenReturn(Optional.empty());

        Optional<Book> result = bookService.getBookById(bookId);

        assertTrue(result.isEmpty());
        verify(bookRepository).findById(bookId);
    }

    @Test
    void deleteBook_ShouldCallRepositoryDelete() {
        Long bookId = 1L;

        bookService.deleteBook(bookId);

        verify(bookRepository).deleteById(bookId);
    }
}
