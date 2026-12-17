package com.novastack.promptpulse.service;


import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novastack.promptpulse.dto.UsageRequest;
import com.novastack.promptpulse.dto.UsageResponse;
import com.novastack.promptpulse.model.Engineer;
import com.novastack.promptpulse.model.LlmModel;
import com.novastack.promptpulse.model.UsageLog;
import com.novastack.promptpulse.repository.EngineerRepository;
import com.novastack.promptpulse.repository.LlmModelRepository;
import com.novastack.promptpulse.repository.UsageLogRepository;


@Service
public class UsageService {

    private final UsageLogRepository usageLogRepository;
    private final EngineerRepository engineerRepository;
    private final LlmModelRepository modelRepository;

    public UsageService(UsageLogRepository usageLogRepository,
                        EngineerRepository engineerRepository,
                        LlmModelRepository modelRepository) {
        this.usageLogRepository = usageLogRepository;
        this.engineerRepository = engineerRepository;
        this.modelRepository = modelRepository;
    }

    @Transactional
    public UsageLog recordUsage(Long engineerId, Long modelId,
                                int inputTokens, int outputTokens, String purpose) {

        Engineer engineer = engineerRepository.findById(engineerId)
            .orElseThrow(() -> new NotFoundException("Engineer not found: " + engineerId));

        LlmModel model = modelRepository.findById(modelId)
            .orElseThrow(() -> new NotFoundException("Model not found: " + modelId));

        if (!engineer.isActive()) {
            throw new BadRequestException("Engineer is not active");
        }
        if (!model.isActive()) {
            throw new BadRequestException("Model is not active");
        }
        if (inputTokens < 0 || outputTokens < 0) {
            throw new BadRequestException("Token quantities must be non-negative");
        }

        UsageLog log = new UsageLog(engineer, model, inputTokens, outputTokens,
                                    purpose, LocalDateTime.now());
        return usageLogRepository.save(log);
    }
    public List<UsageResponse> getAllUsages() {
        return usageLogRepository.findAll().stream()
            .map(this::toResponse)
            .toList();
    }

    public UsageResponse toResponse(UsageLog u) {
        return new UsageResponse(u.getId(),
            u.getEngineer().getFullName(),
            u.getModel().getModelName(),
            u.getInputTokens(), u.getOutputTokens(),
            u.getPurpose(), u.getUsedAt());
    }
    public UsageResponse createUsage(UsageRequest r) {
        UsageLog saved = recordUsage(r.engineerId(), r.modelId(),
                                     r.inputTokens(), r.outputTokens(), r.purpose());
        return toResponse(saved);
    }
}