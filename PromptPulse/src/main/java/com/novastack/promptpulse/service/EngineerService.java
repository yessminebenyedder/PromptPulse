package com.novastack.promptpulse.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.novastack.promptpulse.dto.EngineerResponse;
import com.novastack.promptpulse.dto.QuotaResponse;
import com.novastack.promptpulse.model.Engineer;
import com.novastack.promptpulse.repository.EngineerRepository;
import com.novastack.promptpulse.repository.UsageLogRepository;

@Service
public class EngineerService {

    private final EngineerRepository engineerRepository;
    private final UsageLogRepository usageLogRepository;

    public EngineerService(EngineerRepository engineerRepository,
                           UsageLogRepository usageLogRepository) {
        this.engineerRepository = engineerRepository;
        this.usageLogRepository = usageLogRepository;
    }

    public List<EngineerResponse> getAllEngineers() {
        return engineerRepository.findAll().stream()
            .map(e -> new EngineerResponse(e.getId(), e.getFullName(), e.getTeam(),
                                           e.getMonthlyTokenLimit(), e.isActive()))
            .toList();
    }

    public QuotaResponse getQuota(Long id) {
        Engineer e = engineerRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Engineer not found: " + id));

        LocalDateTime start = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LocalDateTime end = start.plusMonths(1);
        long consumed = usageLogRepository.sumTokensBetween(id, start, end);

        int limit = e.getMonthlyTokenLimit();
        long remaining = Math.max(0, limit - consumed);
        double percentage = limit == 0 ? 0 : consumed * 100.0 / limit;

        String status;
        if (percentage >= 100) status = "Quota reached";
        else if (percentage >= 80) status = "Near limit";
        else status = "Normal";

        return new QuotaResponse(e.getId(), e.getFullName(), consumed, limit,
                                 remaining, percentage, status);
    }
}