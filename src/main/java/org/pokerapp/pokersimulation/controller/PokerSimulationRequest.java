package org.pokerapp.pokersimulation.controller;

import java.util.List;

public class PokerSimulationRequest {
    // Each inner list represents a player's 2 hole card strings (e.g., ["AS", "KH"])
    private List<List<String>> playerHands;
    // List of community card strings (e.g., ["2S", "3C", "4D"])
    private List<String> boardCards;
    private int simulations;

    // Getters and Setters (Spring Boot's Jackson will use these for JSON mapping)
    public List<List<String>> getPlayerHands() {
        return playerHands;
    }

    public void setPlayerHands(List<List<String>> playerHands) {
        this.playerHands = playerHands;
    }

    public List<String> getBoardCards() {
        return boardCards;
    }

    public void setBoardCards(List<String> boardCards) {
        this.boardCards = boardCards;
    }

    public int getSimulations() {
        return simulations;
    }

    public void setSimulations(int simulations) {
        this.simulations = simulations;
    }
}
