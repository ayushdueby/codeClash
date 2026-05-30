package com.codeclash.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "problems")
public class Problem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Difficulty difficulty;

    @Column(name = "statement_markdown", nullable = false, columnDefinition = "text")
    private String statementMarkdown;

    @Column(nullable = false, columnDefinition = "text")
    private String constraints;

    @Column(name = "starter_code_java", nullable = false, columnDefinition = "text")
    private String starterCodeJava;

    @Column(name = "hidden_judge_notes", nullable = false, columnDefinition = "text")
    private String hiddenJudgeNotes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public enum Difficulty { EASY, MEDIUM, HARD }

    public UUID getId() { return id; }
    public String getTitle() { return title; }
    public Difficulty getDifficulty() { return difficulty; }
    public String getStatementMarkdown() { return statementMarkdown; }
    public String getConstraints() { return constraints; }
    public String getStarterCodeJava() { return starterCodeJava; }
    public String getHiddenJudgeNotes() { return hiddenJudgeNotes; }
    public Instant getCreatedAt() { return createdAt; }
}
