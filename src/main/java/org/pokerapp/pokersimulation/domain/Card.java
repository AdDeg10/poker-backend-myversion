package org.pokerapp.pokersimulation.domain;

import java.util.Objects;

public class Card implements Comparable<Card> {
    public enum Suit {
        HEARTS("H"), DIAMONDS("D"), CLUBS("C"), SPADES("S");

        private final String symbol;

        Suit(String symbol) {
            this.symbol = symbol;
        }

        public String getSymbol() {
            return symbol;
        }

        public static Suit fromSymbol(char symbol) {
            for (Suit suit : Suit.values()) {
                if (suit.getSymbol().charAt(0) == Character.toUpperCase(symbol)) {
                    return suit;
                }
            }
            throw new IllegalArgumentException("Unknown suit symbol: " + symbol);
        }
    }

    public enum Rank {
        TWO("2"), THREE("3"), FOUR("4"), FIVE("5"), SIX("6"), SEVEN("7"), EIGHT("8"), NINE("9"),
        TEN("T"), JACK("J"), QUEEN("Q"), KING("K"), ACE("A");

        private final String symbol;

        Rank(String symbol) {
            this.symbol = symbol;
        }

        public String getSymbol() {
            return symbol;
        }

        public static Rank fromSymbol(char symbol) {
            for (Rank rank : Rank.values()) {
                if (rank.getSymbol().charAt(0) == Character.toUpperCase(symbol)) {
                    return rank;
                }
            }
            // Special handling for '10' as it's two characters but represented by 'T'
            if (Character.toUpperCase(symbol) == 'T') return TEN;
            throw new IllegalArgumentException("Unknown rank symbol: " + symbol);
        }
    }

    private final Rank rank;
    private final Suit suit;

    public Card(Rank rank, Suit suit) {
        this.rank = rank;
        this.suit = suit;
    }

    public Rank getRank() { return rank; }
    public Suit getSuit() { return suit; }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Card)) return false;
        Card other = (Card) obj;
        return rank == other.rank && suit == other.suit;
    }

    @Override
    public int hashCode() {
        return Objects.hash(rank, suit);
    }

    @Override
    public String toString() {
        // Returns format like "AS", "TH"
        return rank.getSymbol() + suit.getSymbol();
    }

    @Override
    public int compareTo(Card other) {
        // Primary comparison by rank, then by suit (though suit comparison is usually not critical in poker)
        int rankCompare = this.rank.compareTo(other.rank);
        if (rankCompare != 0) {
            return rankCompare;
        }
        return this.suit.compareTo(other.suit);
    }
}
