package com.library.model;

/**
 * Represents a faculty member with extended privileges.
 * Demonstrates: Inheritance, Different behavior through polymorphism
 *
 * @author Yuwani Samaranayake
 * @version 1.0
 */
public class FacultyMember extends Member {

    private static final int MAX_BOOKS = 10;
    private static final int LOAN_PERIOD_DAYS = 30;

    private final String department;

    public FacultyMember(String name, String email, String department) {
        super(name, email);
        this.department = department;
    }

    public FacultyMember(String memberId, String name, String email, String department) {
        super(memberId, name, email);
        this.department = department;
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
        return "FACULTY";
    }

    public String getDepartment() {
        return department;
    }
}