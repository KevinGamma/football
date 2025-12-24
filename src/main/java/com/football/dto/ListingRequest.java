package com.football.dto;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class ListingRequest {
    @NotNull
    private Long playerId;

    @NotNull
    private Long teamId;

    private BigDecimal recommendedFee;

    private String remark;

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

    public BigDecimal getRecommendedFee() {
        return recommendedFee;
    }

    public void setRecommendedFee(BigDecimal recommendedFee) {
        this.recommendedFee = recommendedFee;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
