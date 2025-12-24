package com.football.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class TradeRequest {
    @NotNull
    private Long fromTeamId;

    @NotNull
    private Long toTeamId;

    @NotNull
    @Min(0)
    private BigDecimal fee;

    @NotNull
    private Long outPlayer1Id;

    private Long outPlayer2Id;

    private Long inPlayer1Id;

    private Long inPlayer2Id;

    public Long getFromTeamId() {
        return fromTeamId;
    }

    public void setFromTeamId(Long fromTeamId) {
        this.fromTeamId = fromTeamId;
    }

    public Long getToTeamId() {
        return toTeamId;
    }

    public void setToTeamId(Long toTeamId) {
        this.toTeamId = toTeamId;
    }

    public BigDecimal getFee() {
        return fee;
    }

    public void setFee(BigDecimal fee) {
        this.fee = fee;
    }

    public Long getOutPlayer1Id() {
        return outPlayer1Id;
    }

    public void setOutPlayer1Id(Long outPlayer1Id) {
        this.outPlayer1Id = outPlayer1Id;
    }

    public Long getOutPlayer2Id() {
        return outPlayer2Id;
    }

    public void setOutPlayer2Id(Long outPlayer2Id) {
        this.outPlayer2Id = outPlayer2Id;
    }

    public Long getInPlayer1Id() {
        return inPlayer1Id;
    }

    public void setInPlayer1Id(Long inPlayer1Id) {
        this.inPlayer1Id = inPlayer1Id;
    }

    public Long getInPlayer2Id() {
        return inPlayer2Id;
    }

    public void setInPlayer2Id(Long inPlayer2Id) {
        this.inPlayer2Id = inPlayer2Id;
    }
}

