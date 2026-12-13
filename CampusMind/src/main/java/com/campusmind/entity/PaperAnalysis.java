package com.campusmind.entity;

import jakarta.persistence.*;

@Entity
public class PaperAnalysis {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "paper_id", unique = true)
    private ResearchPaper paper;
    @Column(nullable = false, columnDefinition = "LONGTEXT")
    private String content;
    /** True when the paper was too long and only part of it was analysed. */
    @Column(nullable = false)
    private boolean partialText;

    protected PaperAnalysis() { }

    public PaperAnalysis(ResearchPaper paper, String content, boolean partialText) {
        this.paper = paper;
        this.content = content;
        this.partialText = partialText;
    }

    public String getContent() { return content; }
    public boolean isPartialText() { return partialText; }
}
