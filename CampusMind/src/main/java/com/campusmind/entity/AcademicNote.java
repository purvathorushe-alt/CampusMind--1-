package com.campusmind.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class AcademicNote {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "student_id")
    private Student student;
    @Column(nullable = false, length = 200)
    private String title;
    @Column(nullable = false, length = 60)
    private String topic;
    @Column(nullable = false, columnDefinition = "LONGTEXT")
    private String content;
    private LocalDateTime createdAt = LocalDateTime.now();

    protected AcademicNote() { }

    public AcademicNote(Student student, String title, String topic, String content) {
        this.student = student;
        this.title = title;
        this.topic = topic;
        this.content = content;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getTopic() { return topic; }
    public String getContent() { return content; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
