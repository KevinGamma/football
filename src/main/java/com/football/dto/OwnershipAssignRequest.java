package com.football.dto;

import jakarta.validation.constraints.NotNull;

public class OwnershipAssignRequest {
    @NotNull
    private Long playerId;

    @NotNull
    private Long teamId;

    private boolean force;

    public Long getPlayerId() {
        return playerId;
    }

    public void setPlayerId(Long playerId) {
        this.playerId = playerId;
    }

    public Long getTeamId() {
        return teamId;
    }

    public void setTeamId(Long teamId) {
        this.teamId = teamId;
    }

    public boolean isForce() {
        return force;
    }

    public void setForce(boolean force) {
        this.force = force;
    }
}
