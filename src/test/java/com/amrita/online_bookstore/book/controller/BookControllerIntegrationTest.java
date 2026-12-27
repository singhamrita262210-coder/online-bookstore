
package com.amrita.online_bookstore.book.controller;

import com.amrita.online_bookstore.book.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class BookControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BookRepository bookRepository;

    private static final String VALID_BOOK = """
            {
                "title": "Clean Code",
                "author": "Robert C. Martin",
                "price": 700.0,
                "description": "A guide to writing clean code",
                "stock": 20
            }
            """;

    private static final SimpleGrantedAuthority USER_AUTHORITY =
            new SimpleGrantedAuthority("SCOPE_USER");

    @BeforeEach
    void setUp() {
        bookRepository.deleteAll();
    }

    private Long createBook() throws Exception {
        mockMvc.perform(post("/api/books")
                        .with(jwt().authorities(USER_AUTHORITY))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BOOK))
                .andExpect(status().isCreated());

        return bookRepository.findAll().get(0).getId();
    }

    @Test
    void addBook_ShouldReturnCreated() throws Exception {
        mockMvc.perform(post("/api/books")
                        .with(jwt().authorities(USER_AUTHORITY))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BOOK))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Clean Code"))
                .andExpect(jsonPath("$.stock").value(20));
    }

    @Test
    void getAllBooks_ShouldReturnBookList() throws Exception {
        createBook();

        mockMvc.perform(get("/api/books")
                        .with(jwt().authorities(USER_AUTHORITY)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Clean Code"))
                .andExpect(jsonPath("$[0].stock").value(20));
    }

    @Test
    void getBookById_ShouldReturnBook() throws Exception {
        Long bookId = createBook();

        mockMvc.perform(get("/api/books/" + bookId)
                        .with(jwt().authorities(USER_AUTHORITY)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(bookId))
                .andExpect(jsonPath("$.stock").value(20));
    }

    @Test
    void getBookById_WhenBookDoesNotExist_ShouldReturnNotFound()
            throws Exception {

        mockMvc.perform(get("/api/books/99999")
                        .with(jwt().authorities(USER_AUTHORITY)))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateBook_ShouldReturnUpdatedBook() throws Exception {
        Long bookId = createBook();

        String updatedBook = """
                {
                    "title": "Effective Java",
                    "author": "Joshua Bloch",
                    "price": 850.0,
                    "description": "Java programming best practices",
                    "stock": 35
                }
                """;

        mockMvc.perform(put("/api/books/" + bookId)
                        .with(jwt().authorities(USER_AUTHORITY))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatedBook))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Effective Java"))
                .andExpect(jsonPath("$.stock").value(35));
    }

    @Test
    void updateBook_WhenBookDoesNotExist_ShouldReturnNotFound()
            throws Exception {

        mockMvc.perform(put("/api/books/99999")
                        .with(jwt().authorities(USER_AUTHORITY))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BOOK))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteBook_ShouldReturnNoContent() throws Exception {
        Long bookId = createBook();

        mockMvc.perform(delete("/api/books/" + bookId)
                        .with(jwt().authorities(USER_AUTHORITY)))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteBook_WhenBookDoesNotExist_ShouldReturnNotFound()
            throws Exception {

        mockMvc.perform(delete("/api/books/99999")
                        .with(jwt().authorities(USER_AUTHORITY)))
                .andExpect(status().isNotFound());
    }

    @Test
    void addBook_WithInvalidData_ShouldReturnBadRequest()
            throws Exception {

        String invalidBook = """
                {
                    "title": "",
                    "author": "",
                    "price": 0,
                    "description": "",
                    "stock": -5
                }
                """;

        mockMvc.perform(post("/api/books")
                        .with(jwt().authorities(USER_AUTHORITY))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBook))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getBooksWithoutAuthentication_ShouldReturnUnauthorized()
            throws Exception {

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void addBookWithoutUserAuthority_ShouldReturnForbidden()
            throws Exception {

        mockMvc.perform(post("/api/books")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BOOK))
                .andExpect(status().isForbidden());
    }
}
