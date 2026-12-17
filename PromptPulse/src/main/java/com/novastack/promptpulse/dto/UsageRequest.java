package com.novastack.promptpulse.dto;

public record UsageRequest(Long engineerId, Long modelId,
                           int inputTokens, int outputTokens, String purpose) {
}