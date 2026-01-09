package com.library.repository;

import com.library.model.Transaction;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Repository for Transaction entities.
 *
 * @author Yuwani Samaranayake
 * @version 1.0
 */
public class TransactionRepository implements Repository<Transaction> {

    private final Map<String, Transaction> transactions = new ConcurrentHashMap<>();

    @Override
    public void save(Transaction transaction) {
        Objects.requireNonNull(transaction, "Transaction cannot be null");
        transactions.put(transaction.getTransactionId(), transaction);
    }

    @Override
    public Optional<Transaction> findById(String id) {
        return Optional.ofNullable(transactions.get(id));
    }

    @Override
    public List<Transaction> findAll() {
        return new ArrayList<>(transactions.values());
    }

    @Override
    public boolean deleteById(String id) {
        return transactions.remove(id) != null;
    }

    @Override
    public int count() {
        return transactions.size();
    }

    /**
     * Find active (not completed) transactions
     */
    public List<Transaction> findActive() {
        return transactions.values().stream()
                .filter(t -> !t.isCompleted())
                .collect(Collectors.toList());
    }

    /**
     * Find transactions by member
     */
    public List<Transaction> findByMember(String memberId) {
        return transactions.values().stream()
                .filter(t -> t.getMemberId().equals(memberId))
                .collect(Collectors.toList());
    }

    /**
     * Find transactions by book
     */
    public List<Transaction> findByBook(String bookId) {
        return transactions.values().stream()
                .filter(t -> t.getBookId().equals(bookId))
                .collect(Collectors.toList());
    }

    /**
     * Find overdue transactions
     */
    public List<Transaction> findOverdue() {
        return transactions.values().stream()
                .filter(t -> !t.isCompleted() && t.isOverdue())
                .collect(Collectors.toList());
    }

    /**
     * Find active transaction for specific book
     */
    public Optional<Transaction> findActiveByBook(String bookId) {
        return transactions.values().stream()
                .filter(t -> !t.isCompleted() && t.getBookId().equals(bookId))
                .findFirst();
    }
}