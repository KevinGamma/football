package com.football.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "ownership")
public class Ownership {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "player_id", unique = true, nullable = false)
    private Player player;

    @ManyToOne
    @JoinColumn(name = "team_id", nullable = false)
    private Team team;

    @Column(name = "locked_trade_id")
    private Long lockedTradeId;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public Team getTeam() {
        return team;
    }

    public void setTeam(Team team) {
        this.team = team;
    }

    public Long getLockedTradeId() {
        return lockedTradeId;
    }

    public void setLockedTradeId(Long lockedTradeId) {
        this.lockedTradeId = lockedTradeId;
    }
}

