package com.library.service;

import com.library.exception.BookNotFoundException;
import com.library.exception.MemberNotFoundException;
import com.library.exception.TransactionNotFoundException;
import com.library.model.*;
import com.library.repository.BookRepository;
import com.library.repository.MemberRepository;
import com.library.repository.TransactionRepository;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Main business logic service for library operations.
 * Demonstrates: Service layer pattern, Transaction coordination, Exception handling
 *
 * @author Yuwani Samaranayake
 * @version 1.0
 */
public class LibraryService {

    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;
    private final TransactionRepository transactionRepository;

    /**
     * Constructor with dependency injection
     */
    public LibraryService(BookRepository bookRepository,
                          MemberRepository memberRepository,
                          TransactionRepository transactionRepository) {
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
        this.transactionRepository = transactionRepository;
    }

    // === BOOK OPERATIONS ===

    /**
     * Add new book to library
     */
    public Book addBook(String isbn, String title, String author, String genre, int year) {
        Book book = new Book.Builder(isbn, title, author)
                .genre(genre)
                .publicationYear(year)
                .build();

        bookRepository.save(book);
        return book;
    }

    /**
     * Search books by query
     */
    public List<Book> searchBooks(String query) {
        return bookRepository.search(query);
    }

    /**
     * Get all available books
     */
    public List<Book> getAvailableBooks() {
        return bookRepository.findAvailable();
    }

    /**
     * Get books by genre
     */
    public List<Book> getBooksByGenre(String genre) {
        return bookRepository.findByGenre(genre);
    }

    /**
     * Get book by ID
     */
    public Book getBookById(String bookId) throws BookNotFoundException {
        return bookRepository.findById(bookId)
                .orElseThrow(() -> new BookNotFoundException(bookId));
    }

    // === MEMBER OPERATIONS ===

    /**
     * Register new student member
     */
    public Member registerStudent(String name, String email, String studentId) {
        StudentMember member = new StudentMember(name, email, studentId);
        memberRepository.save(member);
        return member;
    }

    /**
     * Register new faculty member
     */
    public Member registerFaculty(String name, String email, String department) {
        FacultyMember member = new FacultyMember(name, email, department);
        memberRepository.save(member);
        return member;
    }

    /**
     * Register new public member
     */
    public Member registerPublic(String name, String email, String address) {
        PublicMember member = new PublicMember(name, email, address);
        memberRepository.save(member);
        return member;
    }

    /**
     * Get all members
     */
    public List<Member> getAllMembers() {
        return memberRepository.findAll();
    }

    /**
     * Search members by name or email
     */
    public List<Member> searchMembers(String query) {
        String lowerQuery = query.toLowerCase();
        return memberRepository.findAll().stream()
                .filter(m -> m.getName().toLowerCase().contains(lowerQuery) ||
                        m.getEmail().toLowerCase().contains(lowerQuery))
                .collect(Collectors.toList());
    }

    /**
     * Get member by ID
     */
    public Member getMemberById(String memberId) throws MemberNotFoundException {
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new MemberNotFoundException(memberId));
    }

    // === TRANSACTION OPERATIONS ===

    /**
     * Borrow a book
     * Demonstrates: Transaction coordination, Exception handling
     */
    public Transaction borrowBook(String memberId, String bookId)
            throws MemberNotFoundException, BookNotFoundException {

        // Validate member exists
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new MemberNotFoundException(memberId));

        // Validate book exists
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new BookNotFoundException(bookId));

        // Check business rules
        if (!book.isAvailable()) {
            throw new IllegalStateException("Book is not available: " + book.getTitle());
        }

        if (!member.canBorrow()) {
            throw new IllegalStateException(
                    String.format("Member has reached borrowing limit (%d/%d books)",
                            member.getBorrowedBookIds().size(), member.getMaxBooks()));
        }

        if (member.isSuspended()) {
            throw new IllegalStateException("Member account is suspended");
        }

        // Create transaction
        Transaction transaction = new Transaction(
                memberId, bookId, member.getLoanPeriodDays());

        // Update state
        book.setAvailable(false);
        member.borrowBook(bookId);

        // Persist changes
        transactionRepository.save(transaction);
        bookRepository.save(book);
        memberRepository.save(member);

        return transaction;
    }

    /**
     * Return a book
     */
    public double returnBook(String transactionId)
            throws TransactionNotFoundException, BookNotFoundException, MemberNotFoundException {

        // Find transaction
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new TransactionNotFoundException(transactionId));

        if (transaction.isCompleted()) {
            throw new IllegalStateException("Transaction already completed");
        }

        // Get book and member
        Book book = bookRepository.findById(transaction.getBookId())
                .orElseThrow(() -> new BookNotFoundException(transaction.getBookId()));

        Member member = memberRepository.findById(transaction.getMemberId())
                .orElseThrow(() -> new MemberNotFoundException(transaction.getMemberId()));

        // Mark transaction as returned
        transaction.markReturned();

        // Update state
        book.setAvailable(true);
        member.returnBook(transaction.getBookId());

        // Persist changes
        transactionRepository.save(transaction);
        bookRepository.save(book);
        memberRepository.save(member);

        // Calculate and return late fee
        return transaction.calculateLateFee();
    }

    /**
     * Get all active transactions
     */
    public List<Transaction> getActiveTransactions() {
        return transactionRepository.findActive();
    }

    /**
     * Get overdue transactions
     */
    public List<Transaction> getOverdueTransactions() {
        return transactionRepository.findOverdue();
    }

    /**
     * Get member's transaction history
     */
    public List<Transaction> getMemberTransactions(String memberId) {
        return transactionRepository.findByMember(memberId);
    }

    /**
     * Get transaction by ID
     */
    public Transaction getTransactionById(String transactionId) throws TransactionNotFoundException {
        return transactionRepository.findById(transactionId)
                .orElseThrow(() -> new TransactionNotFoundException(transactionId));
    }

    // === STATISTICS ===

    /**
     * Get library statistics
     */
    public LibraryStatistics getStatistics() {
        int totalBooks = bookRepository.count();
        long availableBooks = bookRepository.findAvailable().size();
        int totalMembers = memberRepository.count();
        int activeTransactions = transactionRepository.findActive().size();
        int overdueTransactions = transactionRepository.findOverdue().size();

        double totalLateFees = transactionRepository.findOverdue().stream()
                .mapToDouble(Transaction::calculateLateFee)
                .sum();

        return new LibraryStatistics(
                totalBooks, (int)availableBooks, totalMembers,
                activeTransactions, overdueTransactions, totalLateFees
        );
    }

    /**
     * Inner class for statistics
     */
    public static class LibraryStatistics {
        public final int totalBooks;
        public final int availableBooks;
        public final int totalMembers;
        public final int activeTransactions;
        public final int overdueTransactions;
        public final double totalLateFees;

        public LibraryStatistics(int totalBooks, int availableBooks, int totalMembers,
                                 int activeTransactions, int overdueTransactions, double totalLateFees) {
            this.totalBooks = totalBooks;
            this.availableBooks = availableBooks;
            this.totalMembers = totalMembers;
            this.activeTransactions = activeTransactions;
            this.overdueTransactions = overdueTransactions;
            this.totalLateFees = totalLateFees;
        }
    }
}