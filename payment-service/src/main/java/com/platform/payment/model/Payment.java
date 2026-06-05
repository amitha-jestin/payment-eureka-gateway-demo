package com.platform.payment.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Immutable Payment model using Java 21 record.
 */
public record Payment(
        Long id,
        Long orderId,
        Long userId,
        BigDecimal amount,
        String currency,
        String method,
        String status,
        LocalDateTime processedAt
) {}
