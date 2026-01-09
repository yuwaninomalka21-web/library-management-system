package com.library.repository;

import com.library.model.Member;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Repository for Member entities.
 *
 * @author Yuwani Samaranayake
 * @version 1.0
 */
public class MemberRepository implements Repository<Member> {

    private final Map<String, Member> members = new ConcurrentHashMap<>();

    @Override
    public void save(Member member) {
        Objects.requireNonNull(member, "Member cannot be null");
        members.put(member.getMemberId(), member);
    }

    @Override
    public Optional<Member> findById(String id) {
        return Optional.ofNullable(members.get(id));
    }

    @Override
    public List<Member> findAll() {
        return new ArrayList<>(members.values());
    }

    @Override
    public boolean deleteById(String id) {
        return members.remove(id) != null;
    }

    @Override
    public int count() {
        return members.size();
    }

    /**
     * Find member by email
     */
    public Optional<Member> findByEmail(String email) {
        return members.values().stream()
                .filter(member -> member.getEmail().equalsIgnoreCase(email))
                .findFirst();
    }

    /**
     * Find members by type
     */
    public List<Member> findByType(String type) {
        return members.values().stream()
                .filter(member -> member.getMemberType().equals(type))
                .collect(Collectors.toList());
    }

    /**
     * Find members with overdue books
     */
    public List<Member> findWithBorrowedBooks() {
        return members.values().stream()
                .filter(member -> !member.getBorrowedBookIds().isEmpty())
                .collect(Collectors.toList());
    }
}