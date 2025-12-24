package com.football.dto;

import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;

public class TeamRequest {
    @NotBlank
    private String teamName;

    private String coachName;

    private String coachQq;

    private BigDecimal initialBudget;

    public String getTeamName() {
        return teamName;
    }

    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }

    public String getCoachName() {
        return coachName;
    }

    public void setCoachName(String coachName) {
        this.coachName = coachName;
    }

    public String getCoachQq() {
        return coachQq;
    }

    public void setCoachQq(String coachQq) {
        this.coachQq = coachQq;
    }

    public BigDecimal getInitialBudget() {
        return initialBudget;
    }

    public void setInitialBudget(BigDecimal initialBudget) {
        this.initialBudget = initialBudget;
    }
}
