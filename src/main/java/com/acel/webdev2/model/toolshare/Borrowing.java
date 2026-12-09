
package com.acel.webdev2.model.toolshare;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "borrowing")
public class Borrowing {

    @EmbeddedId
    private BorrowingId id;

    @Column(name = "return_date")
    private LocalDate returnDate;

    public Borrowing() {
    }

    public Borrowing(BorrowingId id, LocalDate returnDate) {
        this.id = id;
        this.returnDate = returnDate;
    }

    public BorrowingId getId() {
        return id;
    }

    public void setId(BorrowingId id) {
        this.id = id;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }
}
