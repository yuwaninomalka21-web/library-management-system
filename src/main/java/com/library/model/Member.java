package com.library.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Abstract base class for library members.
 * Demonstrates: Abstract classes, Template Method Pattern, Polymorphism
 *
 * @author Yuwani Samaranayake
 * @version 1.0
 */
public abstract class Member {

    protected final String memberId;
    protected final String name;
    protected final String email;
    protected final List<String> borrowedBookIds;
    protected boolean suspended;

    /**
     * Protected constructor for subclasses
     */
    protected Member(String name, String email) {
        this(UUID.randomUUID().toString(), name, email);
    }

    /**
     * Constructor with explicit ID (for persistence)
     */
    protected Member(String memberId, String name, String email) {
        this.memberId = Objects.requireNonNull(memberId, "Member ID cannot be null");
        this.name = Objects.requireNonNull(name, "Name cannot be null");
        this.email = Objects.requireNonNull(email, "Email cannot be null");
        this.borrowedBookIds = new ArrayList<>();
        this.suspended = false;
    }

    // Abstract methods - subclasses must implement
    public abstract int getMaxBooks();
    public abstract int getLoanPeriodDays();
    public abstract String getMemberType();

    // Getters
    public String getMemberId() { return memberId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public boolean isSuspended() { return suspended; }
    public void setSuspended(boolean suspended) { this.suspended = suspended; }

    /**
     * Returns unmodifiable list to protect internal state
     */
    public List<String> getBorrowedBookIds() {
        return Collections.unmodifiableList(borrowedBookIds);
    }

    /**
     * Check if member can borrow more books
     */
    public final boolean canBorrow() {
        return !suspended && borrowedBookIds.size() < getMaxBooks();
    }

    /**
     * Template method pattern - defines algorithm structure
     * Subclasses can override hooks but not the main flow
     */
    public final void borrowBook(String bookId) {
        if (suspended) {
            throw new IllegalStateException("Cannot borrow - account suspended");
        }

        if (!canBorrow()) {
            throw new IllegalStateException("Borrowing limit reached: " + getMaxBooks());
        }

        // Hook for subclass-specific behavior
        onBeforeBorrow(bookId);

        borrowedBookIds.add(bookId);

        // Hook for subclass-specific behavior
        onAfterBorrow(bookId);
    }

    /**
     * Return a book
     */
    public final void returnBook(String bookId) {
        if (!borrowedBookIds.remove(bookId)) {
            throw new IllegalArgumentException("Book not borrowed by this member: " + bookId);
        }

        onAfterReturn(bookId);
    }

    // Extension points for subclasses (hooks)
    protected void onBeforeBorrow(String bookId) {
        // Default: do nothing
    }

    protected void onAfterBorrow(String bookId) {
        // Default: do nothing
    }

    protected void onAfterReturn(String bookId) {
        // Default: do nothing
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Member member = (Member) o;
        return Objects.equals(memberId, member.memberId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(memberId);
    }

    @Override
    public String toString() {
        return String.format("%s{id='%s', name='%s', email='%s', type='%s', borrowed=%d/%d, suspended=%s}",
                getClass().getSimpleName(), memberId, name, email, getMemberType(),
                borrowedBookIds.size(), getMaxBooks(), suspended);
    }
}