package com.library.model;

/**
 * Represents a student member with specific borrowing rules.
 * Demonstrates: Inheritance, Method Overriding
 *
 * @author Yuwani Samaranayake
 * @version 1.0
 */
public class StudentMember extends Member {

    private static final int MAX_BOOKS = 3;
    private static final int LOAN_PERIOD_DAYS = 14;

    private final String studentId;

    public StudentMember(String name, String email, String studentId) {
        super(name, email);
        this.studentId = studentId;
    }

    public StudentMember(String memberId, String name, String email, String studentId) {
        super(memberId, name, email);
        this.studentId = studentId;
    }

    @Override
    public int getMaxBooks() {
        return MAX_BOOKS;
    }

    @Override
    public int getLoanPeriodDays() {
        return LOAN_PERIOD_DAYS;
    }

    @Override
    public String getMemberType() {
        return "STUDENT";
    }

    public String getStudentId() {
        return studentId;
    }

    @Override
    protected void onAfterBorrow(String bookId) {
        // Student-specific logic: could send reminder email
        System.out.println("Student " + studentId + " borrowed book: " + bookId);
    }
}