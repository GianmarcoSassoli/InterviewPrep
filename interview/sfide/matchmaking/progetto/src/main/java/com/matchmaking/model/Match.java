package com.matchmaking.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

/** A match between two players. It is being played until it has a winner. */
@Entity
@Table(name = "matches")
public class Match {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Player playerOne;

    @ManyToOne(optional = false)
    private Player playerTwo;

    @ManyToOne
    private Player winner;

    private Instant startedAt;

    protected Match() {}

    public Match(Player playerOne, Player playerTwo, Instant startedAt) {
        this.playerOne = playerOne;
        this.playerTwo = playerTwo;
        this.startedAt = startedAt;
    }

    /** The player with this id, who must be in the match. */
    public Player player(long playerId) {
        if (playerOne.getId() == playerId) {
            return playerOne;
        }
        if (playerTwo.getId() == playerId) {
            return playerTwo;
        }
        throw new IllegalArgumentException("Player " + playerId + " is not in this match");
    }

    public Player opponentOf(Player player) {
        return player.getId().equals(playerOne.getId()) ? playerTwo : playerOne;
    }

    public Long getId() {
        return id;
    }

    public Player getPlayerOne() {
        return playerOne;
    }

    public Player getPlayerTwo() {
        return playerTwo;
    }

    public Player getWinner() {
        return winner;
    }

    public void setWinner(Player winner) {
        this.winner = winner;
    }

    public Instant getStartedAt() {
        return startedAt;
    }
}
