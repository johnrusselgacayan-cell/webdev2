
package com.acel.webdev2.model.toolshare;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

@Embeddable
public class BorrowingId implements Serializable {

    @Column(name = "member_id")
    private Integer memberId;

    @Column(name = "tool_id")
    private Integer toolId;

    @Column(name = "borrow_date")
    private LocalDate borrowDate;

    public BorrowingId() {
    }

    public BorrowingId(Integer memberId, Integer toolId, LocalDate borrowDate) {
        this.memberId = memberId;
        this.toolId = toolId;
        this.borrowDate = borrowDate;
    }

    public Integer getMemberId() {
        return memberId;
    }

    public void setMemberId(Integer memberId) {
        this.memberId = memberId;
    }

    public Integer getToolId() {
        return toolId;
    }

    public void setToolId(Integer toolId) {
        this.toolId = toolId;
    }

    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    public void setBorrowDate(LocalDate borrowDate) {
        this.borrowDate = borrowDate;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BorrowingId that)) return false;
        return Objects.equals(memberId, that.memberId)
                && Objects.equals(toolId, that.toolId)
                && Objects.equals(borrowDate, that.borrowDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(memberId, toolId, borrowDate);
    }
}
