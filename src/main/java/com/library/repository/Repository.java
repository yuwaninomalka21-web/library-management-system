package com.library.repository;

import java.util.List;
import java.util.Optional;

/**
 * Generic repository interface for data access.
 * Demonstrates: Generics, Interface design
 *
 * @param <T> Entity type
 * @author Yuwani Samaranayake
 * @version 1.0
 */
public interface Repository<T> {

    /**
     * Save or update entity
     * @param entity Entity to save
     */
    void save(T entity);

    /**
     * Find entity by ID
     * @param id Entity ID
     * @return Optional containing entity if found
     */
    Optional<T> findById(String id);

    /**
     * Get all entities
     * @return List of all entities
     */
    List<T> findAll();

    /**
     * Delete entity by ID
     * @param id Entity ID
     * @return true if deleted
     */
    boolean deleteById(String id);

    /**
     * Get count of all entities
     * @return Total count
     */
    int count();
}