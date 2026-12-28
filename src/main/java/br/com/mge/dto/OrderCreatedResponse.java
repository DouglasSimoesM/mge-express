package br.com.mge.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderCreatedResponse(
        Long id,
        String customerName,
        String whatsapp,
        String address,
        LocalDateTime desiredAt,
        String description,
        String photoPath,
        String status,
        BigDecimal grossAmount,
        Long serviceId,
        String serviceName,
        boolean fixedPrice,
        Long partnerId,
        LocalDateTime createdAt
) {
}
