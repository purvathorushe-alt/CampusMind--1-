package com.campusmind.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class ResearchPaper {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "student_id")
    private Student student;
    private String fileName;
    @Column(nullable = false, columnDefinition = "int default 0")
    private int pageCount;
    @Column(columnDefinition = "LONGTEXT")
    private String extractedText;
    private LocalDateTime uploadedAt = LocalDateTime.now();

    protected ResearchPaper() { }

    public ResearchPaper(Student student, String fileName, int pageCount, String extractedText) {
        this.student = student;
        this.fileName = fileName;
        this.pageCount = pageCount;
        this.extractedText = extractedText;
    }

    public Long getId() { return id; }
    public String getFileName() { return fileName; }
    public int getPageCount() { return pageCount; }
    public String getExtractedText() { return extractedText; }
    public LocalDateTime getUploadedAt() { return uploadedAt; }
}
