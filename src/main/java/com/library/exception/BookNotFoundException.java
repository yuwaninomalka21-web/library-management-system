package com.library.exception;

/**
 * Exception thrown when a book is not found.
 * Demonstrates: Custom checked exceptions
 *
 * @author Yuwani Samaranayake
 * @version 1.0
 */
public class BookNotFoundException extends Exception {

    private final String bookId;

    public BookNotFoundException(String bookId) {
        super("Book not found with ID: " + bookId);
        this.bookId = bookId;
    }

    public BookNotFoundException(String bookId, String message) {
        super(message);
        this.bookId = bookId;
    }

    public String getBookId() {
        return bookId;
    }
}