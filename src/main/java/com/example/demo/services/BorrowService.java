package com.example.demo.services;

import com.example.demo.models.Books;
import com.example.demo.models.BorrowRecord;
import com.example.demo.repository.BookRepository;
import com.example.demo.repository.BorrowRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.Optional;

@Service
public class BorrowService {
    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private BorrowRecordRepository borrowRecordRepository;

    public String borrowBook(Long bookId, Long userId) {
        Optional<Books> bookOpt = bookRepository.findById(bookId);
        if (bookOpt.isPresent()) {
            Books book = bookOpt.get();
            if ("AVAILABLE".equals(book.getStatus())) {
                book.setStatus("BORROWED");
                bookRepository.save(book);

                BorrowRecord record = new BorrowRecord();
                record.setBookId(bookId);
                record.setUserId(userId);
                record.setBorrowDate(LocalDate.now());
                record.setStatus("BORROWED");
                borrowRecordRepository.save(record);

                return "Book borrowed successfully";
            } else {
                return "Error: Book is already borrowed";
            }
        }
        return "Error: Book not found";
    }

    public String returnBook(Long bookId) {
        Optional<Books> bookOpt = bookRepository.findById(bookId);
        if (bookOpt.isPresent()) {
            Books book = bookOpt.get();
            book.setStatus("AVAILABLE");
            bookRepository.save(book);

            Optional<BorrowRecord> recordOpt = borrowRecordRepository.findByBookIdAndStatus(bookId, "BORROWED");
            if (recordOpt.isPresent()) {
                BorrowRecord record = recordOpt.get();
                record.setReturnDate(LocalDate.now());
                record.setStatus("RETURNED");
                borrowRecordRepository.save(record);
                return "Book returned successfully";
            }
        }
        return "Error: Book not found or not borrowed";
    }
}
