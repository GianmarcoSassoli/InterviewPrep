package com.matchmaking.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.time.Instant;

/** A player who is waiting for an opponent. */
@Entity
public class LobbyEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "player_id", unique = true)
    private Player player;

    private Instant since;

    protected LobbyEntry() {}

    public LobbyEntry(Player player, Instant since) {
        this.player = player;
        this.since = since;
    }

    public Player getPlayer() {
        return player;
    }

    public Instant getSince() {
        return since;
    }
}
