package service;

import com.library.exception.*;
import com.library.model.*;
import com.library.repository.*;
import com.library.service.LibraryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for LibraryService.
 *
 * @author Yuwani Samaranayake
 * @version 1.0
 */
class LibraryServiceTest {

    private LibraryService service;
    private BookRepository bookRepo;
    private MemberRepository memberRepo;
    private TransactionRepository transactionRepo;

    @BeforeEach
    void setUp() {
        bookRepo = new BookRepository();
        memberRepo = new MemberRepository();
        transactionRepo = new TransactionRepository();
        service = new LibraryService(bookRepo, memberRepo, transactionRepo);
    }

    @Test
    void testAddBook() {
        Book book = service.addBook("978-0134685991", "Effective Java",
                "Joshua Bloch", "Programming", 2018);

        assertNotNull(book);
        assertEquals(1, bookRepo.count());
    }

    @Test
    void testRegisterStudent() {
        Member member = service.registerStudent("Alice", "alice@edu", "S123");

        assertNotNull(member);
        assertInstanceOf(StudentMember.class, member);
        assertEquals("STUDENT", member.getMemberType());
        assertEquals(3, member.getMaxBooks());
        assertEquals(14, member.getLoanPeriodDays());
    }

    @Test
    void testBorrowBook() throws Exception {
        Book book = service.addBook("978-0134685991", "Effective Java",
                "Joshua Bloch", "Programming", 2018);
        Member member = service.registerStudent("Alice", "alice@edu", "S123");

        Transaction transaction = service.borrowBook(member.getMemberId(), book.getId());

        assertNotNull(transaction);
        assertFalse(book.isAvailable());
        assertEquals(1, member.getBorrowedBookIds().size());
        assertEquals(1, transactionRepo.findActive().size());
    }

    @Test
    void testBorrowNonexistentBook() {
        Member member = service.registerStudent("Alice", "alice@edu", "S123");

        assertThrows(BookNotFoundException.class, () -> {
            service.borrowBook(member.getMemberId(), "nonexistent-id");
        });
    }

    @Test
    void testReturnBook() throws Exception {
        Book book = service.addBook("978-0134685991", "Effective Java",
                "Joshua Bloch", "Programming", 2018);
        Member member = service.registerStudent("Alice", "alice@edu", "S123");

        Transaction transaction = service.borrowBook(member.getMemberId(), book.getId());
        double lateFee = service.returnBook(transaction.getTransactionId());

        assertEquals(0.0, lateFee); // No late fee if returned on time
        assertTrue(book.isAvailable());
        assertEquals(0, member.getBorrowedBookIds().size());
        assertTrue(transaction.isCompleted());
    }

    @Test
    void testBorrowingLimit() throws Exception {
        Member member = service.registerStudent("Alice", "alice@edu", "S123");

        // Borrow maximum allowed books (3 for students)
        for (int i = 0; i < 3; i++) {
            Book book = service.addBook("ISBN-" + i, "Title " + i, "Author", "Genre", 2024);
            service.borrowBook(member.getMemberId(), book.getId());
        }

        // Try to borrow one more - should fail
        Book extraBook = service.addBook("ISBN-extra", "Extra Book", "Author", "Genre", 2024);

        assertThrows(IllegalStateException.class, () -> {
            service.borrowBook(member.getMemberId(), extraBook.getId());
        });
    }

    @Test
    void testGetStatistics() throws Exception {
        // Add data
        service.addBook("ISBN1", "Book1", "Author", "Genre", 2024);
        service.addBook("ISBN2", "Book2", "Author", "Genre", 2024);
        service.registerStudent("Alice", "alice@edu", "S123");

        LibraryService.LibraryStatistics stats = service.getStatistics();

        assertEquals(2, stats.totalBooks);
        assertEquals(2, stats.availableBooks);
        assertEquals(1, stats.totalMembers);
        assertEquals(0, stats.activeTransactions);
    }
}