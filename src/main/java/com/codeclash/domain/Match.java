package com.codeclash.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "matches")
public class Match {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "problem_id", nullable = false)
    private Problem problem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player_white_id", nullable = false)
    private User playerWhite;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player_black_id", nullable = false)
    private User playerBlack;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Status status = Status.WAITING;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "ended_at")
    private Instant endedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "winner_id")
    private User winner;

    @Column(name = "elo_delta_white", nullable = false)
    private int eloDeltaWhite = 0;

    @Column(name = "elo_delta_black", nullable = false)
    private int eloDeltaBlack = 0;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public enum Status { WAITING, IN_PROGRESS, JUDGING, COMPLETE, ABANDONED }

    public UUID getId() { return id; }
    public Problem getProblem() { return problem; }
    public User getPlayerWhite() { return playerWhite; }
    public User getPlayerBlack() { return playerBlack; }
    public Status getStatus() { return status; }
    public Instant getStartedAt() { return startedAt; }
    public Instant getEndedAt() { return endedAt; }
    public User getWinner() { return winner; }
    public int getEloDeltaWhite() { return eloDeltaWhite; }
    public int getEloDeltaBlack() { return eloDeltaBlack; }
    public Instant getCreatedAt() { return createdAt; }

    public void setProblem(Problem problem) { this.problem = problem; }
    public void setPlayerWhite(User playerWhite) { this.playerWhite = playerWhite; }
    public void setPlayerBlack(User playerBlack) { this.playerBlack = playerBlack; }
    public void setStatus(Status status) { this.status = status; }
    public void setStartedAt(Instant startedAt) { this.startedAt = startedAt; }
    public void setEndedAt(Instant endedAt) { this.endedAt = endedAt; }
    public void setWinner(User winner) { this.winner = winner; }
    public void setEloDeltaWhite(int eloDeltaWhite) { this.eloDeltaWhite = eloDeltaWhite; }
    public void setEloDeltaBlack(int eloDeltaBlack) { this.eloDeltaBlack = eloDeltaBlack; }
}
