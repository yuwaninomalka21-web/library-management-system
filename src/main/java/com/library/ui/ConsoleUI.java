package com.library.ui;

import com.library.exception.BookNotFoundException;
import com.library.exception.MemberNotFoundException;
import com.library.exception.TransactionNotFoundException;
import com.library.model.*;
import com.library.service.LibraryService;
import com.library.service.LibraryService.LibraryStatistics;

import java.util.List;
import java.util.Scanner;

/**
 * Console-based user interface for the library system.
 * Demonstrates: User interaction, Exception handling, Menu-driven interface
 *
 * @author Yuwani Samaranayake
 * @version 1.0
 */
public class ConsoleUI {

    private final LibraryService libraryService;
    private final Scanner scanner;

    public ConsoleUI(LibraryService libraryService) {
        this.libraryService = libraryService;
        this.scanner = new Scanner(System.in);
    }

    /**
     * Main menu loop
     */
    public void start() {
        printHeader();

        boolean running = true;
        while (running) {
            printMainMenu();

            try {
                int choice = Integer.parseInt(scanner.nextLine().trim());

                switch (choice) {
                    case 1 -> bookManagementMenu();
                    case 2 -> memberManagementMenu();
                    case 3 -> transactionMenu();
                    case 4 -> displayStatistics();
                    case 5 -> {
                        System.out.println("\n✓ Thank you for using Library Management System!");
                        System.out.println("  Goodbye!");
                        running = false;
                    }
                    default -> System.out.println("\n❌ Invalid choice. Please enter 1-5.");
                }

            } catch (NumberFormatException e) {
                System.out.println("\n❌ Please enter a valid number (1-5).");
            } catch (Exception e) {
                System.out.println("\n❌ An error occurred: " + e.getMessage());
                e.printStackTrace();
            }
        }

        scanner.close();
    }

    private void printHeader() {
        System.out.println("═══════════════════════════════════════");
        System.out.println("   Library Management System v1.0");
        System.out.println("═══════════════════════════════════════");
        System.out.println();
    }

    private void printMainMenu() {
        System.out.println("\n═══ MAIN MENU ═══");
        System.out.println("1. Book Management");
        System.out.println("2. Member Management");
        System.out.println("3. Transaction Management");
        System.out.println("4. View Statistics");
        System.out.println("5. Exit");
        System.out.print("\nSelect option: ");
    }

    // === BOOK MANAGEMENT ===

    private void bookManagementMenu() {
        System.out.println("\n═══ BOOK MANAGEMENT ═══");
        System.out.println("1. Add New Book");
        System.out.println("2. Search Books");
        System.out.println("3. View All Books");
        System.out.println("4. View Available Books");
        System.out.println("5. Back to Main Menu");
        System.out.print("\nSelect option: ");

        try {
            int choice = Integer.parseInt(scanner.nextLine().trim());

            switch (choice) {
                case 1 -> addBook();
                case 2 -> searchBooks();
                case 3 -> viewAllBooks();
                case 4 -> viewAvailableBooks();
                case 5 -> { /* Return to main menu */ }
                default -> System.out.println("\n❌ Invalid choice.");
            }
        } catch (NumberFormatException e) {
            System.out.println("\n❌ Please enter a valid number.");
        }
    }

    private void addBook() {
        System.out.println("\n--- Add New Book ---");

        try {
            System.out.print("ISBN: ");
            String isbn = scanner.nextLine().trim();

            if (isbn.isEmpty()) {
                System.out.println("❌ ISBN cannot be empty.");
                return;
            }

            System.out.print("Title: ");
            String title = scanner.nextLine().trim();

            if (title.isEmpty()) {
                System.out.println("❌ Title cannot be empty.");
                return;
            }

            System.out.print("Author: ");
            String author = scanner.nextLine().trim();

            if (author.isEmpty()) {
                System.out.println("❌ Author cannot be empty.");
                return;
            }

            System.out.print("Genre: ");
            String genre = scanner.nextLine().trim();
            if (genre.isEmpty()) {
                genre = "General";
            }

            System.out.print("Publication Year: ");
            int year = Integer.parseInt(scanner.nextLine().trim());

            Book book = libraryService.addBook(isbn, title, author, genre, year);
            System.out.println("\n✓ Book added successfully!");
            System.out.println("  ID: " + book.getId());
            System.out.println("  Title: " + book.getTitle());
            System.out.println("  Author: " + book.getAuthor());
            System.out.println("  Genre: " + book.getGenre());

        } catch (NumberFormatException e) {
            System.out.println("\n❌ Invalid year format.");
        } catch (Exception e) {
            System.out.println("\n❌ Error adding book: " + e.getMessage());
        }
    }

    private void searchBooks() {
        System.out.println("\n--- Search Books ---");
        System.out.print("Enter search query (title/author/ISBN/genre): ");
        String query = scanner.nextLine().trim();

        List<Book> results = libraryService.searchBooks(query);

        if (results.isEmpty()) {
            System.out.println("\n❌ No books found matching: " + query);
        } else {
            System.out.println("\n✓ Found " + results.size() + " book(s):");
            displayBooks(results);
        }
    }

    private void viewAllBooks() {
        List<Book> books = libraryService.searchBooks("");
        System.out.println("\n═══ All Books (" + books.size() + ") ═══");
        displayBooks(books);
    }

    private void viewAvailableBooks() {
        List<Book> books = libraryService.getAvailableBooks();
        System.out.println("\n═══ Available Books (" + books.size() + ") ═══");
        displayBooks(books);
    }

    private void displayBooks(List<Book> books) {
        if (books.isEmpty()) {
            System.out.println("No books to display.");
            return;
        }

        System.out.println("\n" + "─".repeat(110));
        System.out.printf("%-36s %-20s %-30s %-20s %-10s%n",
                "Book ID", "ISBN", "Title", "Author", "Status");
        System.out.println("─".repeat(110));

        for (Book book : books) {
            System.out.printf("%-36s %-20s %-30s %-20s %-10s%n",
                    book.getId(),
                    truncate(book.getIsbn(), 20),
                    truncate(book.getTitle(), 30),
                    truncate(book.getAuthor(), 20),
                    book.isAvailable() ? "Available" : "Borrowed");
        }
        System.out.println("─".repeat(110));
    }

    // === MEMBER MANAGEMENT ===

    private void memberManagementMenu() {
        System.out.println("\n═══ MEMBER MANAGEMENT ═══");
        System.out.println("1. Register Student");
        System.out.println("2. Register Faculty");
        System.out.println("3. Register Public Member");
        System.out.println("4. Search Members");
        System.out.println("5. View All Members");
        System.out.println("6. Back to Main Menu");
        System.out.print("\nSelect option: ");

        try {
            int choice = Integer.parseInt(scanner.nextLine().trim());

            switch (choice) {
                case 1 -> registerStudent();
                case 2 -> registerFaculty();
                case 3 -> registerPublic();
                case 4 -> searchMembers();
                case 5 -> viewAllMembers();
                case 6 -> { /* Return to main menu */ }
                default -> System.out.println("\n❌ Invalid choice.");
            }
        } catch (NumberFormatException e) {
            System.out.println("\n❌ Please enter a valid number.");
        }
    }

    private void registerStudent() {
        System.out.println("\n--- Register Student ---");

        try {
            System.out.print("Name: ");
            String name = scanner.nextLine().trim();

            System.out.print("Email: ");
            String email = scanner.nextLine().trim();

            System.out.print("Student ID: ");
            String studentId = scanner.nextLine().trim();

            if (name.isEmpty() || email.isEmpty() || studentId.isEmpty()) {
                System.out.println("❌ All fields are required.");
                return;
            }

            Member member = libraryService.registerStudent(name, email, studentId);
            System.out.println("\n✓ Student registered successfully!");
            printMemberDetails(member);

        } catch (Exception e) {
            System.out.println("\n❌ Error registering student: " + e.getMessage());
        }
    }

    private void registerFaculty() {
        System.out.println("\n--- Register Faculty ---");

        try {
            System.out.print("Name: ");
            String name = scanner.nextLine().trim();

            System.out.print("Email: ");
            String email = scanner.nextLine().trim();

            System.out.print("Department: ");
            String department = scanner.nextLine().trim();

            if (name.isEmpty() || email.isEmpty() || department.isEmpty()) {
                System.out.println("❌ All fields are required.");
                return;
            }

            Member member = libraryService.registerFaculty(name, email, department);
            System.out.println("\n✓ Faculty member registered successfully!");
            printMemberDetails(member);

        } catch (Exception e) {
            System.out.println("\n❌ Error registering faculty: " + e.getMessage());
        }
    }

    private void registerPublic() {
        System.out.println("\n--- Register Public Member ---");

        try {
            System.out.print("Name: ");
            String name = scanner.nextLine().trim();

            System.out.print("Email: ");
            String email = scanner.nextLine().trim();

            System.out.print("Address: ");
            String address = scanner.nextLine().trim();

            if (name.isEmpty() || email.isEmpty() || address.isEmpty()) {
                System.out.println("❌ All fields are required.");
                return;
            }

            Member member = libraryService.registerPublic(name, email, address);
            System.out.println("\n✓ Public member registered successfully!");
            printMemberDetails(member);

        } catch (Exception e) {
            System.out.println("\n❌ Error registering public member: " + e.getMessage());
        }
    }

    private void searchMembers() {
        System.out.println("\n--- Search Members ---");
        System.out.print("Enter search query (name/email): ");
        String query = scanner.nextLine().trim();

        List<Member> results = libraryService.searchMembers(query);

        if (results.isEmpty()) {
            System.out.println("\n❌ No members found matching: " + query);
        } else {
            System.out.println("\n✓ Found " + results.size() + " member(s):");
            displayMembers(results);
        }
    }

    private void viewAllMembers() {
        List<Member> members = libraryService.getAllMembers();
        System.out.println("\n═══ All Members (" + members.size() + ") ═══");
        displayMembers(members);
    }

    private void displayMembers(List<Member> members) {
        if (members.isEmpty()) {
            System.out.println("No members to display.");
            return;
        }

        System.out.println("\n" + "─".repeat(110));
        System.out.printf("%-36s %-25s %-12s %-30s %-10s%n",
                "Member ID", "Name", "Type", "Email", "Books");
        System.out.println("─".repeat(110));

        for (Member member : members) {
            System.out.printf("%-36s %-25s %-12s %-30s %2d/%-2d%n",
                    member.getMemberId(),
                    truncate(member.getName(), 25),
                    member.getMemberType(),
                    truncate(member.getEmail(), 30),
                    member.getBorrowedBookIds().size(),
                    member.getMaxBooks());
        }
        System.out.println("─".repeat(110));
    }

    private void printMemberDetails(Member member) {
        System.out.println("  Member ID: " + member.getMemberId());
        System.out.println("  Name: " + member.getName());
        System.out.println("  Type: " + member.getMemberType());
        System.out.println("  Max Books: " + member.getMaxBooks());
        System.out.println("  Loan Period: " + member.getLoanPeriodDays() + " days");
    }

    // === TRANSACTION MANAGEMENT ===

    private void transactionMenu() {
        System.out.println("\n═══ TRANSACTION MANAGEMENT ═══");
        System.out.println("1. Borrow Book");
        System.out.println("2. Return Book");
        System.out.println("3. View Active Transactions");
        System.out.println("4. View Overdue Transactions");
        System.out.println("5. Back to Main Menu");
        System.out.print("\nSelect option: ");

        try {
            int choice = Integer.parseInt(scanner.nextLine().trim());

            switch (choice) {
                case 1 -> borrowBook();
                case 2 -> returnBook();
                case 3 -> viewActiveTransactions();
                case 4 -> viewOverdueTransactions();
                case 5 -> { /* Return to main menu */ }
                default -> System.out.println("\n❌ Invalid choice.");
            }
        } catch (NumberFormatException e) {
            System.out.println("\n❌ Please enter a valid number.");
        }
    }

    private void borrowBook() {
        System.out.println("\n--- Borrow Book ---");

        try {
            System.out.print("Member ID: ");
            String memberId = scanner.nextLine().trim();

            System.out.print("Book ID: ");
            String bookId = scanner.nextLine().trim();

            if (memberId.isEmpty() || bookId.isEmpty()) {
                System.out.println("❌ Both Member ID and Book ID are required.");
                return;
            }

            // Get member and book details for display
            Member member = libraryService.getMemberById(memberId);
            Book book = libraryService.getBookById(bookId);

            Transaction transaction = libraryService.borrowBook(memberId, bookId);

            System.out.println("\n✓ Book borrowed successfully!");
            System.out.println("  Transaction ID: " + transaction.getTransactionId());
            System.out.println("  Member: " + member.getName() + " (" + member.getMemberType() + ")");
            System.out.println("  Book: " + book.getTitle() + " by " + book.getAuthor());
            System.out.println("  Borrow Date: " + transaction.getBorrowDate());
            System.out.println("  Due Date: " + transaction.getDueDate());
            System.out.println("  Late Fee Rate: $0.50/day");

        } catch (MemberNotFoundException e) {
            System.out.println("\n❌ Member not found: " + e.getMemberId());
        } catch (BookNotFoundException e) {
            System.out.println("\n❌ Book not found: " + e.getBookId());
        } catch (IllegalStateException e) {
            System.out.println("\n❌ Cannot borrow: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("\n❌ Error: " + e.getMessage());
        }
    }

    private void returnBook() {
        System.out.println("\n--- Return Book ---");

        try {
            System.out.print("Transaction ID: ");
            String transactionId = scanner.nextLine().trim();

            if (transactionId.isEmpty()) {
                System.out.println("❌ Transaction ID is required.");
                return;
            }

            // Get transaction details before returning
            Transaction transaction = libraryService.getTransactionById(transactionId);
            Member member = libraryService.getMemberById(transaction.getMemberId());
            Book book = libraryService.getBookById(transaction.getBookId());

            double lateFee = libraryService.returnBook(transactionId);

            System.out.println("\n✓ Book returned successfully!");
            System.out.println("  Member: " + member.getName());
            System.out.println("  Book: " + book.getTitle());
            System.out.println("  Borrow Date: " + transaction.getBorrowDate());
            System.out.println("  Due Date: " + transaction.getDueDate());

            if (lateFee > 0) {
                System.out.printf("  Late Fee: $%.2f%n", lateFee);
                System.out.println("  (Returned " + transaction.getDaysLate() + " days late)");
            } else {
                System.out.println("  No late fee (returned on time)");
            }

        } catch (TransactionNotFoundException e) {
            System.out.println("\n❌ Transaction not found: " + e.getTransactionId());
        } catch (BookNotFoundException e) {
            System.out.println("\n❌ Book not found: " + e.getBookId());
        } catch (MemberNotFoundException e) {
            System.out.println("\n❌ Member not found: " + e.getMemberId());
        } catch (IllegalStateException e) {
            System.out.println("\n❌ Cannot return: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("\n❌ Error: " + e.getMessage());
        }
    }

    private void viewActiveTransactions() {
        List<Transaction> transactions = libraryService.getActiveTransactions();
        System.out.println("\n═══ Active Transactions (" + transactions.size() + ") ═══");
        displayTransactions(transactions);
    }

    private void viewOverdueTransactions() {
        List<Transaction> transactions = libraryService.getOverdueTransactions();
        System.out.println("\n═══ Overdue Transactions (" + transactions.size() + ") ═══");
        displayTransactions(transactions);
    }

    private void displayTransactions(List<Transaction> transactions) {
        if (transactions.isEmpty()) {
            System.out.println("No transactions to display.");
            return;
        }

        System.out.println("\n" + "─".repeat(120));
        System.out.printf("%-36s %-36s %-12s %-12s %-10s %-10s%n",
                "Transaction ID", "Member ID", "Borrowed", "Due Date", "Days Late", "Late Fee");
        System.out.println("─".repeat(120));

        for (Transaction t : transactions) {
            System.out.printf("%-36s %-36s %-12s %-12s %-10d $%-9.2f%n",
                    t.getTransactionId(),
                    t.getMemberId(),
                    t.getBorrowDate(),
                    t.getDueDate(),
                    t.getDaysLate(),
                    t.calculateLateFee());
        }
        System.out.println("─".repeat(120));
    }

    // === STATISTICS ===

    private void displayStatistics() {
        LibraryStatistics stats = libraryService.getStatistics();

        System.out.println("\n═══════════════════════════════════════");
        System.out.println("         LIBRARY STATISTICS");
        System.out.println("═══════════════════════════════════════");
        System.out.println();

        System.out.println("📚 Book Statistics:");
        System.out.println("  Total Books: " + stats.totalBooks);

        if (stats.totalBooks > 0) {
            double availablePercent = 100.0 * stats.availableBooks / stats.totalBooks;
            System.out.println("  Available: " + stats.availableBooks +
                    " (" + String.format("%.1f%%", availablePercent) + ")");
            System.out.println("  Borrowed: " + (stats.totalBooks - stats.availableBooks));
        }
        System.out.println();

        System.out.println("👥 Member Statistics:");
        System.out.println("  Total Members: " + stats.totalMembers);
        System.out.println();

        System.out.println("📋 Transaction Statistics:");
        System.out.println("  Active Transactions: " + stats.activeTransactions);
        System.out.println("  Overdue Books: " + stats.overdueTransactions);
        System.out.printf("  Total Late Fees: $%.2f%n", stats.totalLateFees);
        System.out.println();
        System.out.println("═══════════════════════════════════════");
    }

    // === UTILITY METHODS ===

    private String truncate(String str, int maxLength) {
        if (str == null) return "";
        if (str.length() <= maxLength) return str;
        return str.substring(0, maxLength - 3) + "...";
    }
}