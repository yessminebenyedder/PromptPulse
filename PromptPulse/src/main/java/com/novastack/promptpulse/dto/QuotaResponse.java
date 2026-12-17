package com.novastack.promptpulse.dto;

public record QuotaResponse(Long engineerId, String engineerName,
                            long consumedTokens, int monthlyLimit,
                            long remainingTokens, double usagePercentage,
                            String status) {
}