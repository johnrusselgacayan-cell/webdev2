
package com.acel.webdev2.repository.toolshare;

import com.acel.webdev2.model.toolshare.Borrowing;
import com.acel.webdev2.model.toolshare.BorrowingId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BorrowingRepository extends JpaRepository<Borrowing, BorrowingId> {
}
