package com.example.libraryapi;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LibraryTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private Library library;

    @Test
    void borrowBook_whenBookDoesNotExist_returnsNotFoundAndSavesNothing() {
        when(bookRepository.findByTitleIgnoreCase("Missing")).thenReturn(Optional.empty());

        String result = library.borrowBook("Missing", "lama");

        assertEquals("Book not found", result);
        verify(bookRepository, never()).save(any());
    }

    @Test
    void borrowBook_whenAlreadyBorrowed_returnsMessageAndSavesNothing() {
        Book book = mock(Book.class);
        when(book.isAvailable()).thenReturn(false);
        when(bookRepository.findByTitleIgnoreCase("Clean Code")).thenReturn(Optional.of(book));

        String result = library.borrowBook("Clean Code", "lama");

        assertEquals("Book is already borrowed", result);
        verify(bookRepository, never()).save(any());
    }

    @Test
    void borrowBook_whenAvailable_marksBorrowedBySaysUserAndSaves() {
        Book book = mock(Book.class);
        when(book.isAvailable()).thenReturn(true);
        when(bookRepository.findByTitleIgnoreCase("Clean Code")).thenReturn(Optional.of(book));

        String result = library.borrowBook("Clean Code", "lama");

        assertEquals("Book borrowed", result);
        verify(book).setAvailable(false);
        verify(book).setBorrowedBy("lama");
        verify(bookRepository).save(book);
    }

    @Test
    void returnBook_whenNotBorrowed_returnsMessageAndSavesNothing() {
        Book book = mock(Book.class);
        when(book.isAvailable()).thenReturn(true);
        when(bookRepository.findByTitleIgnoreCase("Clean Code")).thenReturn(Optional.of(book));

        String result = library.returnBook("Clean Code", "lama");

        assertEquals("Book was not borrowed", result);
        verify(bookRepository, never()).save(any());
    }

    @Test
    void returnBook_whenBorrowedBySomeoneElse_isRejected() {
        Book book = mock(Book.class);
        when(book.isAvailable()).thenReturn(false);
        when(book.getBorrowedBy()).thenReturn("sara");
        when(bookRepository.findByTitleIgnoreCase("Clean Code")).thenReturn(Optional.of(book));

        String result = library.returnBook("Clean Code", "lama");

        assertEquals("You can only return books you borrowed", result);
        verify(bookRepository, never()).save(any());
    }

    @Test
    void returnBook_whenBorrowedByTheSameUser_makesBookAvailableAndSaves() {
        Book book = mock(Book.class);
        when(book.isAvailable()).thenReturn(false);
        when(book.getBorrowedBy()).thenReturn("lama");
        when(bookRepository.findByTitleIgnoreCase("Clean Code")).thenReturn(Optional.of(book));

        String result = library.returnBook("Clean Code", "lama");

        assertEquals("Book returned", result);
        verify(book).setAvailable(true);
        verify(book).setBorrowedBy(null);
        verify(bookRepository).save(book);
    }

    @Test
    void getBooksBorrowedBy_returnsOnlyThatUsersBooks() {
        Book mine = mock(Book.class);
        Book others = mock(Book.class);
        Book free = mock(Book.class);
        when(mine.getBorrowedBy()).thenReturn("lama");
        when(others.getBorrowedBy()).thenReturn("sara");
        when(free.getBorrowedBy()).thenReturn(null);
        when(bookRepository.findAll()).thenReturn(List.of(mine, others, free));

        List<Book> result = library.getBooksBorrowedBy("lama");

        assertEquals(List.of(mine), result);
    }

    @Test
    void getBook_whenIdDoesNotExist_throwsNoSuchElement() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> library.getBook(99L));
    }
}