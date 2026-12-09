
package com.acel.webdev2.controller.toolshare;

import com.acel.webdev2.model.toolshare.Borrowing;
import com.acel.webdev2.repository.toolshare.BorrowingRepository;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/toolshare/borrowings")
public class BorrowingController {

    private final BorrowingRepository borrowingRepository;

    public BorrowingController(BorrowingRepository borrowingRepository) {
        this.borrowingRepository = borrowingRepository;
    }

    @GetMapping
    public List<Borrowing> getBorrowings() {
        return borrowingRepository.findAll();
    }
}
