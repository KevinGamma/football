package com.football.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "trade")
public class Trade {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "from_team_id", nullable = false)
    private Team fromTeam;

    @ManyToOne
    @JoinColumn(name = "to_team_id", nullable = false)
    private Team toTeam;

    @Column(nullable = false)
    private BigDecimal fee;

    @ManyToOne
    @JoinColumn(name = "out_player_1_id", nullable = false)
    private Player outPlayer1;

    @ManyToOne
    @JoinColumn(name = "out_player_2_id")
    private Player outPlayer2;

    @ManyToOne
    @JoinColumn(name = "in_player_1_id")
    private Player inPlayer1;

    @ManyToOne
    @JoinColumn(name = "in_player_2_id")
    private Player inPlayer2;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TradeStatus status;

    private String reason;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Team getFromTeam() {
        return fromTeam;
    }

    public void setFromTeam(Team fromTeam) {
        this.fromTeam = fromTeam;
    }

    public Team getToTeam() {
        return toTeam;
    }

    public void setToTeam(Team toTeam) {
        this.toTeam = toTeam;
    }

    public BigDecimal getFee() {
        return fee;
    }

    public void setFee(BigDecimal fee) {
        this.fee = fee;
    }

    public Player getOutPlayer1() {
        return outPlayer1;
    }

    public void setOutPlayer1(Player outPlayer1) {
        this.outPlayer1 = outPlayer1;
    }

    public Player getOutPlayer2() {
        return outPlayer2;
    }

    public void setOutPlayer2(Player outPlayer2) {
        this.outPlayer2 = outPlayer2;
    }

    public Player getInPlayer1() {
        return inPlayer1;
    }

    public void setInPlayer1(Player inPlayer1) {
        this.inPlayer1 = inPlayer1;
    }

    public Player getInPlayer2() {
        return inPlayer2;
    }

    public void setInPlayer2(Player inPlayer2) {
        this.inPlayer2 = inPlayer2;
    }

    public TradeStatus getStatus() {
        return status;
    }

    public void setStatus(TradeStatus status) {
        this.status = status;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    @Column(name = "reviewed_by")
    private String reviewedBy;

    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }

    public void setReviewedAt(LocalDateTime reviewedAt) {
        this.reviewedAt = reviewedAt;
    }

    public String getReviewedBy() {
        return reviewedBy;
    }

    public void setReviewedBy(String reviewedBy) {
        this.reviewedBy = reviewedBy;
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (status == null) {
            status = TradeStatus.SUBMITTED;
        }
    }
}

