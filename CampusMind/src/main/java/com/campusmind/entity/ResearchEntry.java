package com.campusmind.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** One question and its answer. Follow-ups share a conversationId. */
@Entity
public class ResearchEntry {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "student_id")
    private Student student;
    @Column(nullable = false, length = 36)
    private String conversationId;
    @Column(nullable = false, columnDefinition = "TEXT")
    private String question;
    @Column(nullable = false, columnDefinition = "LONGTEXT")
    private String answer;
    private LocalDateTime createdAt = LocalDateTime.now();

    protected ResearchEntry() { }

    public ResearchEntry(Student student, String conversationId, String question, String answer) {
        this.student = student;
        this.conversationId = conversationId;
        this.question = question;
        this.answer = answer;
    }

    public Long getId() { return id; }
    public String getConversationId() { return conversationId; }
    public String getQuestion() { return question; }
    public String getAnswer() { return answer; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
