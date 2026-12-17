package com.novastack.promptpulse.mcpserver.tools;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import com.novastack.promptpulse.mcpserver.model.Engineer;
import com.novastack.promptpulse.mcpserver.repository.EngineerRepository;
import com.novastack.promptpulse.mcpserver.repository.UsageLogRepository;

@Component
public class MonthlyUsageTools {

    private final EngineerRepository engineerRepository;
    private final UsageLogRepository usageLogRepository;

    public MonthlyUsageTools(EngineerRepository engineerRepository,
                             UsageLogRepository usageLogRepository) {
        this.engineerRepository = engineerRepository;
        this.usageLogRepository = usageLogRepository;
    }

    @McpTool(name = "getMonthlyUsage",
             description = "Returns the tokens consumed this month by an engineer, "
                         + "with the monthly quota, remaining tokens and status")
    public String getMonthlyUsage(
            @McpToolParam(description = "Full name of the engineer, e.g. Nour Ben Salem",
                          required = true) String fullName) {

    	String clean = fullName.trim();
    	String[] words = clean.split("\\s+");
    	String lastWord = words[words.length - 1];

    	Engineer e = engineerRepository.findFirstByFullNameIgnoreCase(clean)
    	        .or(() -> engineerRepository.findFirstByFullNameContainingIgnoreCase(lastWord))
    	        .orElse(null);
        if (e == null) {
            return "Engineer not found: " + fullName;
        }

        LocalDateTime start = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LocalDateTime end = start.plusMonths(1);
        long consumed = usageLogRepository.sumTokensBetween(e.getId(), start, end);

        int limit = e.getMonthlyTokenLimit();
        long remaining = Math.max(0, limit - consumed);
        double pct = limit == 0 ? 0 : consumed * 100.0 / limit;
        String status = pct >= 100 ? "Quota reached" : pct >= 80 ? "Near limit" : "Normal";

        return String.format(
            "Engineer: %s. Consumed this month: %d tokens. Monthly quota: %d tokens. "
          + "Remaining: %d tokens. Usage: %.1f%%. Status: %s.",
            e.getFullName(), consumed, limit, remaining, pct, status);
    }
}