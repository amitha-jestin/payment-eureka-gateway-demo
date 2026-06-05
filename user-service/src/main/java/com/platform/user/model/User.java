package com.platform.user.model;

/**
 * Immutable User model using Java 21 record.
 */
public record User(Long id, String name, String email) {}
