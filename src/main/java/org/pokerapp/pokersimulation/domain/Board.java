package org.pokerapp.pokersimulation.domain;

import java.util.ArrayList;
import java.util.List;

public class Board {
    private final List<Card> communityCards = new ArrayList<>();

    public void addCard(Card card) {
        communityCards.add(card);
    }

    public void addCards(List<Card> cards) {
        communityCards.addAll(cards);
    }

    public List<Card> getCards() {
        return new ArrayList<>(communityCards); // Return a copy
    }

    // New method to set all board cards at once
    public void setCards(List<Card> cards) {
        this.communityCards.clear(); // Clear existing cards
        if (cards != null) {
            this.communityCards.addAll(cards);
        }
    }

}
