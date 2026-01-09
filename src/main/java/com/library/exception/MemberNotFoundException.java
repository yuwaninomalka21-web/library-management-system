package com.library.exception;

/**
 * Exception thrown when a member is not found.
 *
 * @author Yuwani Samaranayake
 * @version 1.0
 */
public class MemberNotFoundException extends Exception {

    private final String memberId;

    public MemberNotFoundException(String memberId) {
        super("Member not found with ID: " + memberId);
        this.memberId = memberId;
    }

    public String getMemberId() {
        return memberId;
    }
}