package com.library;

import com.library.repository.*;
import com.library.service.LibraryService;
import com.library.ui.ConsoleUI;

/**
 * Main application entry point.
 * Demonstrates: Application startup, Dependency injection
 *
 * @author Yuwani Samaranayake
 * @version 1.0
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("Initializing Library Management System...\n");

        // Create repositories
        BookRepository bookRepository = new BookRepository();
        MemberRepository memberRepository = new MemberRepository();
        TransactionRepository transactionRepository = new TransactionRepository();

        // Create service with dependency injection
        LibraryService libraryService = new LibraryService(
                bookRepository, memberRepository, transactionRepository
        );

        // Load sample data
        loadSampleData(libraryService);

        // Start console UI
        ConsoleUI ui = new ConsoleUI(libraryService);
        ui.start();
    }

    /**
     * Load sample data for demonstration
     */
    private static void loadSampleData(LibraryService service) {
        System.out.println("Loading sample data...");

        // Add sample books
        service.addBook("978-0-13-468599-1", "Effective Java", "Joshua Bloch",
                "Programming", 2018);
        service.addBook("978-0-13-489629-1", "Core Java Volume I", "Cay S. Horstmann",
                "Programming", 2022);
        service.addBook("978-0-13-518976-6", "Clean Code", "Robert C. Martin",
                "Programming", 2008);
        service.addBook("978-0-13-235088-4", "The C++ Programming Language", "Bjarne Stroustrup",
                "Programming", 2013);
        service.addBook("978-0-262-03384-8", "Introduction to Algorithms", "CLRS",
                "Computer Science", 2009);

        // Add sample members
        service.registerStudent("Alice Johnson", "alice.johnson@university.edu", "S12345");
        service.registerStudent("Bob Smith", "bob.smith@university.edu", "S12346");
        service.registerFaculty("Dr. Carol White", "carol.white@university.edu", "Computer Science");
        service.registerPublic("David Brown", "david.brown@email.com", "123 Main St");

        System.out.println(" Sample data loaded\n");
    }
}
