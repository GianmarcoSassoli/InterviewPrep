package com.matchmaking.dto;

import com.matchmaking.model.LobbyEntry;
import java.time.Instant;

public record WaitingPlayer(long playerId, String name, Instant since) {

    public static WaitingPlayer of(LobbyEntry entry) {
        return new WaitingPlayer(
                entry.getPlayer().getId(), entry.getPlayer().getName(), entry.getSince());
    }
}
