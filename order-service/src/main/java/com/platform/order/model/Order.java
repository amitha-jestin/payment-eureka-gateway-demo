package com.platform.order.model;

import java.math.BigDecimal;

/**
 * Immutable Order model using Java 21 record.
 */
public record Order(Long id, Long userId, String product, BigDecimal amount, String status) {}
