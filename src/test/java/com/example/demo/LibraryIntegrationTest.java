package com.example.demo;

import com.example.demo.dto.BookDto;
import com.example.demo.dto.LoginRequest;
import com.example.demo.models.Books;
import com.example.demo.repository.BookRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class LibraryIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    public void setup() {
        bookRepository.deleteAll();
        // Users are seeded by @PostConstruct in AuthController, but we can ensure they exist
    }

    @Test
    public void testValidLoginAndBorrowBook() throws Exception {
        // 1. Add a book
        BookDto book = new BookDto();
        book.setBookName("Test Book");
        book.setAuthor("Author");
        book.setDescription("Desc");
        
        mockMvc.perform(post("/api/books/")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(book)))
                .andExpect(status().isOk());

        Long bookId = bookRepository.findAll().get(0).getId();

        // 2. Login
        LoginRequest login = new LoginRequest();
        login.setUsername("student");
        login.setPassword("password");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Login Successful")));

        // 3. Borrow Book
        mockMvc.perform(post("/api/borrow/" + bookId + "/2")) // Assuming student ID is 2
                .andExpect(status().isOk())
                .andExpect(content().string("Book borrowed successfully"));

        // 4. Verify status
        mockMvc.perform(get("/api/books/" + bookId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("BORROWED"));
    }

    @Test
    public void testBorrowUnavailableBook() throws Exception {
        // 1. Add and borrow a book first
        Books book = new Books();
        book.setBookName("Unavailable Book");
        book.setAuthor("Author");
        book.setDescription("Desc");
        book.setStatus("BORROWED");
        bookRepository.save(book);

        Long bookId = book.getId();

        // 2. Try to borrow it again
        mockMvc.perform(post("/api/borrow/" + bookId + "/2"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Error: Book is already borrowed"));
    }

    @Test
    public void testReturnBook() throws Exception {
        // 1. Add a book
        Books book = new Books();
        book.setBookName("Returnable Book");
        book.setAuthor("Author");
        book.setDescription("Desc");
        book.setStatus("AVAILABLE");
        bookRepository.save(book);

        Long bookId = book.getId();

        // 2. Borrow the book first
        mockMvc.perform(post("/api/borrow/" + bookId + "/2"))
                .andExpect(status().isOk());

        // 3. Return book
        mockMvc.perform(post("/api/borrow/return/" + bookId))
                .andExpect(status().isOk())
                .andExpect(content().string("Book returned successfully"));

        // 3. Verify status
        mockMvc.perform(get("/api/books/" + bookId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("AVAILABLE"));
    }

    @Test
    public void testAddNewBook() throws Exception {
        BookDto book = new BookDto();
        book.setBookName("New Catalog Book");
        book.setAuthor("Author");
        book.setDescription("Desc");

        mockMvc.perform(post("/api/books/")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(book)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/books/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("New Catalog Book")));
    }

    @Test
    public void testInvalidLoginAttempt() throws Exception {
        LoginRequest login = new LoginRequest();
        login.setUsername("student");
        login.setPassword("wrongpassword");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("Access Denied"));
    }
}
