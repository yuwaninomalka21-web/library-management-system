package com.library.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.UUID;

/**
 * Represents a book borrowing transaction.
 * Demonstrates: Date/Time API, Business logic
 *
 * @author Yuwani Samaranayake
 * @version 1.0
 */
public class Transaction {

    private static final double DAILY_LATE_FEE = 0.50;

    private final String transactionId;
    private final String memberId;
    private final String bookId;
    private final LocalDate borrowDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;
    private boolean completed;

    /**
     * Create new transaction
     */
    public Transaction(String memberId, String bookId, int loanPeriodDays) {
        this(UUID.randomUUID().toString(), memberId, bookId,
                LocalDate.now(), loanPeriodDays);
    }

    /**
     * Constructor for loading from persistence
     */
    public Transaction(String transactionId, String memberId, String bookId,
                       LocalDate borrowDate, int loanPeriodDays) {
        this.transactionId = Objects.requireNonNull(transactionId);
        this.memberId = Objects.requireNonNull(memberId);
        this.bookId = Objects.requireNonNull(bookId);
        this.borrowDate = Objects.requireNonNull(borrowDate);
        this.dueDate = borrowDate.plusDays(loanPeriodDays);
        this.returnDate = null;
        this.completed = false;
    }

    // Getters
    public String getTransactionId() { return transactionId; }
    public String getMemberId() { return memberId; }
    public String getBookId() { return bookId; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public boolean isCompleted() { return completed; }

    /**
     * Mark transaction as completed (book returned)
     */
    public void markReturned() {
        this.returnDate = LocalDate.now();
        this.completed = true;
    }

    /**
     * Check if book is overdue
     */
    public boolean isOverdue() {
        LocalDate checkDate = returnDate != null ? returnDate : LocalDate.now();
        return checkDate.isAfter(dueDate);
    }

    /**
     * Calculate days late
     */
    public long getDaysLate() {
        if (!isOverdue()) {
            return 0;
        }

        LocalDate checkDate = returnDate != null ? returnDate : LocalDate.now();
        return ChronoUnit.DAYS.between(dueDate, checkDate);
    }

    /**
     * Calculate late fee
     */
    public double calculateLateFee() {
        return getDaysLate() * DAILY_LATE_FEE;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Transaction that = (Transaction) o;
        return Objects.equals(transactionId, that.transactionId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(transactionId);
    }

    @Override
    public String toString() {
        return String.format("Transaction{id='%s', member='%s', book='%s', " +
                        "borrowed=%s, due=%s, returned=%s, overdue=%s, lateFee=%.2f}",
                transactionId, memberId, bookId, borrowDate, dueDate,
                returnDate, isOverdue(), calculateLateFee());
    }
}