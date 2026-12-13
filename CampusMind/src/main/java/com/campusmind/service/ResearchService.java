package com.campusmind.service;

import com.campusmind.ai.AiService;
import com.campusmind.ai.AiService.Message;
import com.campusmind.entity.*;
import com.campusmind.repository.ResearchEntryRepository;
import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class ResearchService {

    private static final String SYSTEM = """
            You are CampusMind, an academic research assistant for college students.
            Answer in Markdown with short headings and clear paragraphs. Define technical terms.
            Be accurate, say when you are unsure, and never invent citations. Keep it under 600 words.""";

    private final AiService ai;
    private final ResearchEntryRepository entries;

    public ResearchService(AiService ai, ResearchEntryRepository entries) {
        this.ai = ai;
        this.entries = entries;
    }

    public ResearchEntry ask(Student student, String conversationId, String mode, String question) {
        List<ResearchEntry> previous = conversationId.isBlank() ? List.of()
                : entries.findByStudentAndConversationIdOrderByIdAsc(student, conversationId);
        // An unknown or foreign conversation id starts a fresh conversation.
        String id = previous.isEmpty() ? UUID.randomUUID().toString() : conversationId;

        List<Message> messages = new ArrayList<>();
        messages.add(new Message("system", SYSTEM));
        // Only the last two exchanges are sent, to stay within token limits.
        for (ResearchEntry e : previous.subList(Math.max(0, previous.size() - 2), previous.size())) {
            messages.add(new Message("user", e.getQuestion()));
            messages.add(new Message("assistant", shorten(e.getAnswer(), 2000)));
        }
        messages.add(new Message("user", instruction(mode) + question));

        String answer = ai.chat(messages, 2000);
        return entries.save(new ResearchEntry(student, id, question, answer));
    }

    private String instruction(String mode) {
        return switch (mode) {
            case "summary" -> "Give a structured summary of this research topic, including open questions:\n";
            case "ideas" -> "Suggest five feasible student research ideas, each with a question and method, on:\n";
            default -> "";
        };
    }

    private String shorten(String text, int max) {
        return text.length() <= max ? text : text.substring(0, max) + "...";
    }
}
