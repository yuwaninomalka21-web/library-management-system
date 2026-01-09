package com.library.model;

/**
 * Represents a public (non-affiliated) member with basic privileges.
 * Demonstrates: Inheritance hierarchy
 *
 * @author Yuwani Samaranayake
 * @version 1.0
 */
public class PublicMember extends Member {

    private static final int MAX_BOOKS = 2;
    private static final int LOAN_PERIOD_DAYS = 7;

    private final String address;

    public PublicMember(String name, String email, String address) {
        super(name, email);
        this.address = address;
    }

    public PublicMember(String memberId, String name, String email, String address) {
        super(memberId, name, email);
        this.address = address;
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
        return "PUBLIC";
    }

    public String getAddress() {
        return address;
    }
}