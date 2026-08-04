package com.library.inventory.service;

import com.library.inventory.exception.DuplicateResourceException;
import com.library.inventory.exception.ResourceNotFoundException;
import com.library.inventory.model.Book;
import com.library.inventory.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    private Book sampleBook;

    @BeforeEach
    void setUp() {
        sampleBook = new Book("Clean Code", "Robert C. Martin", "9780132350884", "Programming", 5, 499.99);
        sampleBook.setId(1L);
    }

    @Test
    void getAllBooks_returnsAllBooks() {
        when(bookRepository.findAll()).thenReturn(List.of(sampleBook));

        List<Book> result = bookService.getAllBooks();

        assertEquals(1, result.size());
        assertEquals("Clean Code", result.get(0).getTitle());
        verify(bookRepository, times(1)).findAll();
    }

    @Test
    void getBookById_whenExists_returnsBook() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(sampleBook));

        Optional<Book> result = bookService.getBookById(1L);

        assertTrue(result.isPresent());
        assertEquals("Clean Code", result.get().getTitle());
    }

    @Test
    void addBook_whenIsbnIsUnique_savesBook() {
        when(bookRepository.existsByIsbn(anyString())).thenReturn(false);
        when(bookRepository.save(any(Book.class))).thenReturn(sampleBook);

        Book result = bookService.addBook(sampleBook);

        assertNotNull(result);
        assertEquals("Clean Code", result.getTitle());
        verify(bookRepository, times(1)).save(sampleBook);
    }

    @Test
    void addBook_whenIsbnAlreadyExists_throwsDuplicateResourceException() {
        when(bookRepository.existsByIsbn(anyString())).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> bookService.addBook(sampleBook));
        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void updateBook_whenExists_updatesAndReturnsBook() {
        Book updatedDetails = new Book("Clean Code (2nd Ed)", "Robert C. Martin", "9780132350884", "Programming", 8,
                549.99);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(sampleBook));
        when(bookRepository.save(any(Book.class))).thenReturn(sampleBook);

        Book result = bookService.updateBook(1L, updatedDetails);

        assertEquals("Clean Code (2nd Ed)", result.getTitle());
        assertEquals(8, result.getQuantity());
        verify(bookRepository, times(1)).save(sampleBook);
    }

    @Test
    void updateBook_whenNotFound_throwsResourceNotFoundException() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> bookService.updateBook(99L, sampleBook));
    }

    @Test
    void deleteBook_whenExists_deletesSuccessfully() {
        when(bookRepository.existsById(1L)).thenReturn(true);

        bookService.deleteBook(1L);

        verify(bookRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteBook_whenNotFound_throwsResourceNotFoundException() {
        when(bookRepository.existsById(99L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> bookService.deleteBook(99L));
        verify(bookRepository, never()).deleteById(any(Long.class));
    }
}