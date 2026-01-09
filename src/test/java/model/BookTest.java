package model;

import com.library.model.Book;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Book class.
 * Demonstrates: JUnit 5 testing
 *
 * @author Yuwani Samaranayake
 * @version 1.0
 */
class BookTest {

    @Test
    void testBookCreation() {
        Book book = new Book.Builder("978-0134685991", "Effective Java", "Joshua Bloch")
                .genre("Programming")
                .publicationYear(2018)
                .build();

        assertNotNull(book);
        assertEquals("978-0134685991", book.getIsbn());
        assertEquals("Effective Java", book.getTitle());
        assertEquals("Joshua Bloch", book.getAuthor());
        assertEquals("Programming", book.getGenre());
        assertEquals(2018, book.getPublicationYear());
        assertTrue(book.isAvailable());
    }

    @Test
    void testBookDefaultGenre() {
        Book book = new Book.Builder("123", "Title", "Author").build();
        assertEquals("General", book.getGenre());
    }

    @Test
    void testNullIsbnThrowsException() {
        assertThrows(NullPointerException.class, () -> {
            new Book.Builder(null, "Title", "Author").build();
        });
    }

    @Test
    void testMatchesQuery() {
        Book book = new Book.Builder("978-0134685991", "Effective Java", "Joshua Bloch")
                .genre("Programming")
                .build();

        assertTrue(book.matchesQuery("java"));
        assertTrue(book.matchesQuery("Bloch"));
        assertTrue(book.matchesQuery("978"));
        assertTrue(book.matchesQuery("programming"));
        assertFalse(book.matchesQuery("Python"));
    }

    @Test
    void testAvailabilityToggle() {
        Book book = new Book.Builder("123", "Title", "Author").build();
        assertTrue(book.isAvailable());

        book.setAvailable(false);
        assertFalse(book.isAvailable());

        book.setAvailable(true);
        assertTrue(book.isAvailable());
    }
}