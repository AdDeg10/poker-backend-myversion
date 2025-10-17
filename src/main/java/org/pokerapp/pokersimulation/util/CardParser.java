package org.pokerapp.pokersimulation.util;

import org.pokerapp.pokersimulation.domain.Card;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class CardParser {

    public static Card parseCardString(String cardString) {
        if (cardString == null || cardString.length() < 2 || cardString.length() > 3) {
            throw new IllegalArgumentException("Invalid card string format: " + cardString);
        }

        char rankChar;
        char suitChar;

        if (cardString.length() == 3 && cardString.startsWith("10")) {
            rankChar = 'T'; // Map "10" to 'T' for Rank.TEN
            suitChar = cardString.charAt(2);
        } else if (cardString.length() == 2) {
            rankChar = cardString.charAt(0);
            suitChar = cardString.charAt(1);
        } else {
            throw new IllegalArgumentException("Invalid card string format: " + cardString);
        }

        Card.Rank rank = Card.Rank.fromSymbol(rankChar);
        Card.Suit suit = Card.Suit.fromSymbol(suitChar);

        return new Card(rank, suit);
    }

    /**
     * Converts a list of card strings into a list of Card objects.
     *
     * @param cardStrings The list of string representations of cards.
     * @return A list of Card objects.
     */
    public static List<Card> parseCardStrings(List<String> cardStrings) {
        if (cardStrings == null) {
            return new ArrayList<>();
        }
        return cardStrings.stream()
                .map(CardParser::parseCardString)
                .collect(Collectors.toList());
    }

    /**
     * Converts a list of Card objects into a list of card strings.
     *
     * @param cards The list of Card objects.
     * @return A list of string representations of cards.
     */
    public static List<String> cardsToStrings(List<Card> cards) {
        if (cards == null) {
            return new ArrayList<>();
        }
        return cards.stream()
                .map(Card::toString)
                .collect(Collectors.toList());
    }
}
