package com.codeclash.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "submissions")
public class Submission {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "match_id", nullable = false)
    private Match match;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, columnDefinition = "text")
    private String code;

    @Column(nullable = false, length = 16)
    private String language = "JAVA";

    @Column(name = "submitted_at", nullable = false)
    private Instant submittedAt = Instant.now();

    @Column(name = "ai_correctness_score")
    private Integer aiCorrectnessScore;

    @Column(name = "ai_quality_score")
    private Integer aiQualityScore;

    @Column(name = "ai_total_score")
    private Integer aiTotalScore;

    @Column(name = "ai_feedback", columnDefinition = "text")
    private String aiFeedback;

    @Column(name = "ai_verdict", length = 16)
    private String aiVerdict;

    public Submission() {}

    public Submission(Match match, User user, String code) {
        this.match = match;
        this.user = user;
        this.code = code;
    }

    public UUID getId() { return id; }
    public Match getMatch() { return match; }
    public User getUser() { return user; }
    public String getCode() { return code; }
    public String getLanguage() { return language; }
    public Instant getSubmittedAt() { return submittedAt; }
    public Integer getAiCorrectnessScore() { return aiCorrectnessScore; }
    public Integer getAiQualityScore() { return aiQualityScore; }
    public Integer getAiTotalScore() { return aiTotalScore; }
    public String getAiFeedback() { return aiFeedback; }
    public String getAiVerdict() { return aiVerdict; }

    public void setAiCorrectnessScore(Integer v) { this.aiCorrectnessScore = v; }
    public void setAiQualityScore(Integer v) { this.aiQualityScore = v; }
    public void setAiTotalScore(Integer v) { this.aiTotalScore = v; }
    public void setAiFeedback(String v) { this.aiFeedback = v; }
    public void setAiVerdict(String v) { this.aiVerdict = v; }
}
