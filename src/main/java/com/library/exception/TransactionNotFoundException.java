package com.library.exception;

/**
 * Exception thrown when a transaction is not found.
 * Demonstrates: Custom checked exceptions
 *
 * @author Yuwani Samaranayake
 * @version 1.0
 */
public class TransactionNotFoundException extends Exception {

    private final String transactionId;

    public TransactionNotFoundException(String transactionId) {
        super("Transaction not found with ID: " + transactionId);
        this.transactionId = transactionId;
    }

    public TransactionNotFoundException(String transactionId, String message) {
        super(message);
        this.transactionId = transactionId;
    }

    public String getTransactionId() {
        return transactionId;
    }
}