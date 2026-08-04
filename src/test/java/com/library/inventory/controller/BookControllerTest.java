package com.library.inventory.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.library.inventory.model.Book;
import com.library.inventory.security.JwtAuthFilter;
import com.library.inventory.service.BookService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private BookService bookService;

    // Security filter is on the classpath but its dependencies (JwtUtil, UserDetailsService)
    // aren't loaded in a @WebMvcTest slice, so we mock it out to avoid context failures.
    @MockBean
    private JwtAuthFilter jwtAuthFilter;

    private Book sampleBook;

    @Test
    void getAllBooks_returnsOkAndBookList() throws Exception {
        sampleBook = new Book("Clean Code", "Robert C. Martin", "9780132350884", "Programming", 5, 499.99);
        sampleBook.setId(1L);

        when(bookService.getAllBooks()).thenReturn(List.of(sampleBook));

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Clean Code"))
                .andExpect(jsonPath("$[0].isbn").value("9780132350884"));
    }

    @Test
    void getBookById_whenExists_returnsOk() throws Exception {
        sampleBook = new Book("Clean Code", "Robert C. Martin", "9780132350884", "Programming", 5, 499.99);
        sampleBook.setId(1L);

        when(bookService.getBookById(1L)).thenReturn(Optional.of(sampleBook));

        mockMvc.perform(get("/api/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Clean Code"));
    }

    @Test
    void getBookById_whenNotFound_returns404() throws Exception {
        when(bookService.getBookById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/books/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void addBook_withValidData_returns201() throws Exception {
        Book newBook = new Book("Effective Java", "Joshua Bloch", "9780134685991", "Programming", 3, 799.0);
        newBook.setId(2L);

        when(bookService.addBook(any(Book.class))).thenReturn(newBook);

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newBook)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Effective Java"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void addBook_withBlankTitle_returns400() throws Exception {
        String invalidBookJson = """
                {
                    "title": "",
                    "author": "Test",
                    "isbn": "1234567890",
                    "quantity": 1,
                    "price": 10.0
                }
                """;

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBookJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation Failed"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteBook_whenExists_returnsOk() throws Exception {
        mockMvc.perform(delete("/api/books/1"))
                .andExpect(status().isOk());
    }
}