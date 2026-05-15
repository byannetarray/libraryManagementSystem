package com.example.demo.repository;

import com.example.demo.models.BorrowRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, Long> {
    Optional<BorrowRecord> findByBookIdAndStatus(Long bookId, String status);
}
