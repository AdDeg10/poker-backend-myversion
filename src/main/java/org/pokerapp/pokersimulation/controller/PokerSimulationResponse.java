package org.pokerapp.pokersimulation.controller;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;


@JsonInclude(JsonInclude.Include.NON_NULL) // Exclude null fields from JSON output
public class PokerSimulationResponse {
    private boolean success;
    private List<PlayerResult> players;
    private double tieRate;
    private String errorMessage;

    public static class PlayerResult {
        private int id;               // 0 = user, 1 = opponent1, etc.
        private List<String> holeCards; // ["AS","KH"], optional for now
        private double winRate;       // e.g. 45.2

        public PlayerResult() {}

        public PlayerResult(int id, List<String> holeCards, double winRate) {
            this.id = id;
            this.holeCards = holeCards;
            this.winRate = winRate;
        }

        public int getId() { return id; }
        public void setId(int id) { this.id = id; }

        public List<String> getHoleCards() { return holeCards; }
        public void setHoleCards(List<String> holeCards) { this.holeCards = holeCards; }

        public double getWinRate() { return winRate; }
        public void setWinRate(double winRate) { this.winRate = winRate; }
    }

    // --- Constructors ---
    public PokerSimulationResponse(List<PlayerResult> players, double tieRate) {
        this.success = true;
        this.players = players;
        this.tieRate = tieRate;
    }

    public PokerSimulationResponse(String errorMessage) {
        this.success = false;
        this.errorMessage = errorMessage;
    }

    // --- Getters / Setters ---
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public List<PlayerResult> getPlayers() { return players; }
    public void setPlayers(List<PlayerResult> players) { this.players = players; }

    public double getTieRate() { return tieRate; }
    public void setTieRate(double tieRate) { this.tieRate = tieRate; }

    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
}

