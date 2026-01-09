package com.library.model;

import java.util.Objects;
import java.util.UUID;

/**
 * Represents a book in the library system.
 * Demonstrates: Immutability, Builder Pattern, Encapsulation
 *
 * @author Yuwani Samaranayake
 * @version 1.0
 */
public final class Book {

    // Immutable fields
    private final String id;
    private final String isbn;
    private final String title;
    private final String author;
    private final String genre;
    private final int publicationYear;

    // Mutable state (controlled access)
    private boolean available;

    /**
     * Private constructor - use Builder to create instances
     */
    private Book(Builder builder) {
        this.id = builder.id != null ? builder.id : UUID.randomUUID().toString();
        this.isbn = Objects.requireNonNull(builder.isbn, "ISBN cannot be null");
        this.title = Objects.requireNonNull(builder.title, "Title cannot be null");
        this.author = Objects.requireNonNull(builder.author, "Author cannot be null");
        this.genre = builder.genre != null ? builder.genre : "General";
        this.publicationYear = builder.publicationYear;
        this.available = true;
    }

    // Getters
    public String getId() { return id; }
    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getGenre() { return genre; }
    public int getPublicationYear() { return publicationYear; }
    public boolean isAvailable() { return available; }

    // Controlled state modification
    public void setAvailable(boolean available) {
        this.available = available;
    }

    /**
     * Checks if book matches search query
     * @param query Search string
     * @return true if title, author, or ISBN contains query
     */
    public boolean matchesQuery(String query) {
        if (query == null || query.isEmpty()) {
            return true;
        }

        String lowerQuery = query.toLowerCase();
        return title.toLowerCase().contains(lowerQuery) ||
                author.toLowerCase().contains(lowerQuery) ||
                isbn.toLowerCase().contains(lowerQuery) ||
                genre.toLowerCase().contains(lowerQuery);
    }

    /**
     * Builder pattern for flexible object construction
     */
    public static class Builder {
        private String id;
        private final String isbn;
        private final String title;
        private final String author;
        private String genre;
        private int publicationYear;

        /**
         * Builder constructor with required fields
         */
        public Builder(String isbn, String title, String author) {
            this.isbn = isbn;
            this.title = title;
            this.author = author;
            this.publicationYear = 2024; // Default
        }

        public Builder id(String id) {
            this.id = id;
            return this;
        }

        public Builder genre(String genre) {
            this.genre = genre;
            return this;
        }

        public Builder publicationYear(int year) {
            this.publicationYear = year;
            return this;
        }

        public Book build() {
            return new Book(this);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Book book = (Book) o;
        return Objects.equals(id, book.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("Book{id='%s', isbn='%s', title='%s', author='%s', genre='%s', year=%d, available=%s}",
                id, isbn, title, author, genre, publicationYear, available);
    }
}