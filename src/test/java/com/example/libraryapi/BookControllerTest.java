package com.example.libraryapi;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookControllerTest {

    @Mock
    private Library library;

    @Mock
    private GeminiService gemini;

    @InjectMocks
    private BookController controller;

    @Test
    void borrowBook_passesTitleAndLoggedInUserToLibrary() {
        Principal user = mock(Principal.class);
        when(user.getName()).thenReturn("lama");
        when(library.borrowBook("Clean Code", "lama")).thenReturn("Borrowed");

        String result = controller.borrowBook("Clean Code", user);

        assertEquals("Borrowed", result);
        verify(library).borrowBook("Clean Code", "lama");
    }

    @Test
    void borrowBook_withoutLogin_returns401AndDoesNotTouchLibrary() {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> controller.borrowBook("Clean Code", null));

        assertEquals(401, ex.getStatusCode().value());
        verifyNoInteractions(library);
    }

    @Test
    void returnBook_withoutLogin_returns401() {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> controller.returnBook("Clean Code", null));

        assertEquals(401, ex.getStatusCode().value());
    }

    @Test
    void getBooks_returnsWhatLibraryReturns() {
        when(library.getBooks()).thenReturn(List.of());

        assertEquals(List.of(), controller.getBooks());
    }
}
