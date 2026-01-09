package com.library.repository;

import com.library.model.Book;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Repository for Book entities.
 * Demonstrates: Generic implementation, Thread-safe collections
 *
 * @author Yuwani Samaranayake
 * @version 1.0
 */
public class BookRepository implements Repository<Book> {

    // Thread-safe storage
    private final Map<String, Book> books = new ConcurrentHashMap<>();

    @Override
    public void save(Book book) {
        Objects.requireNonNull(book, "Book cannot be null");
        books.put(book.getId(), book);
    }

    @Override
    public Optional<Book> findById(String id) {
        return Optional.ofNullable(books.get(id));
    }

    @Override
    public List<Book> findAll() {
        return new ArrayList<>(books.values());
    }

    @Override
    public boolean deleteById(String id) {
        return books.remove(id) != null;
    }

    @Override
    public int count() {
        return books.size();
    }

    /**
     * Find books by ISBN
     */
    public Optional<Book> findByIsbn(String isbn) {
        return books.values().stream()
                .filter(book -> book.getIsbn().equals(isbn))
                .findFirst();
    }

    /**
     * Find books by genre
     */
    public List<Book> findByGenre(String genre) {
        return books.values().stream()
                .filter(book -> book.getGenre().equalsIgnoreCase(genre))
                .collect(Collectors.toList());
    }

    /**
     * Find available books
     */
    public List<Book> findAvailable() {
        return books.values().stream()
                .filter(Book::isAvailable)
                .collect(Collectors.toList());
    }

    /**
     * Search books by query
     */
    public List<Book> search(String query) {
        return books.values().stream()
                .filter(book -> book.matchesQuery(query))
                .collect(Collectors.toList());
    }
}