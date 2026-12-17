package com.novastack.promptpulse.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.session.compaction.TurnCountTrigger;
import org.springframework.ai.session.compaction.WindowCompactionStrategy;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import org.springframework.ai.tool.ToolCallbackProvider;
@Service
public class AiAssistantService {

    private final ChatClient chatClient;
    private final ToolCallbackProvider toolCallbackProvider;

    public AiAssistantService(ChatClient.Builder builder,
            SessionService sessionService,
            ToolCallbackProvider toolCallbackProvider) {
    	this.toolCallbackProvider = toolCallbackProvider;
        this.chatClient = builder
            .defaultSystem("You are the PromptPulse assistant. "
                + "You must never invent database usage figures.")
            .defaultAdvisors(SessionAdvisors.builder(sessionService)
                .compaction(new TurnCountTrigger(20),
                            WindowCompactionStrategy.builder().lastTurns(10).build())
                .build())
            .build();
    }

    public String ask(String question, String conversationId) {
        return chatClient.prompt()
            .user(question)
            .toolCallbacks(toolCallbackProvider)
            .advisors(SessionAdvisors.session(conversationId))
            .call()
            .content();
    }

    public Flux<String> stream(String question, String conversationId) {
        return chatClient.prompt()
            .user(question)
            .toolCallbacks(toolCallbackProvider)
            .advisors(SessionAdvisors.session(conversationId))
            .stream()
            .content();
    }
}