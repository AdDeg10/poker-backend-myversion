package org.pokerapp.pokersimulation.domain;

import java.util.ArrayList;
import java.util.List;

public class Player {
    private final List<Card> holeCards = new ArrayList<>();

    public <E> Player(String s, List<E> es) {
    }

    public Player() {

    }


    public void receiveCard(Card card) {
        holeCards.add(card);
    }

    public List<Card> getCards() {
        return new ArrayList<>(holeCards); // Return a copy
    }

    // New method to set all hole cards at once
    public void setCards(List<Card> cards) {
        this.holeCards.clear(); // Clear existing cards
        if (cards != null) {
            this.holeCards.addAll(cards);
        }
    }
}
