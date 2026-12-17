package com.novastack.promptpulse.mcpserver.model;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "usage_logs")
public class UsageLog {
    @Id
    private Long id;

    @ManyToOne
    @JoinColumn(name = "engineer_id")
    private Engineer engineer;

    @Column(name = "input_tokens")
    private int inputTokens;

    @Column(name = "output_tokens")
    private int outputTokens;

    @Column(name = "used_at")
    private LocalDateTime usedAt;

    public Long getId() { return id; }
    public Engineer getEngineer() { return engineer; }
    public int getInputTokens() { return inputTokens; }
    public int getOutputTokens() { return outputTokens; }
    public LocalDateTime getUsedAt() { return usedAt; }
}