package org.example.domain;

import org.pokerapp.pokersimulation.domain.Card;
import org.pokerapp.pokersimulation.domain.HandRank;

import java.util.*;
import java.util.stream.Collectors;

public class HandEvaluator {
    private static final int HAND_SIZE = 5;
    private static final int STRAIGHT_SIZE = 5;

    public static class HandValue implements Comparable<HandValue> {
        private final HandRank handRank;
        private final List<Card.Rank> rankedCards;

        public HandValue(HandRank handRank, List<Card.Rank> rankedCards) {
            this.handRank = handRank;
            this.rankedCards = new ArrayList<>(rankedCards);
            // Ensure ranked cards are sorted in descending order for consistent comparison
            this.rankedCards.sort(Collections.reverseOrder());
        }

        public HandRank getHandRank() {
            return handRank;
        }
        public List<Card.Rank> getRankedCards() {
            return new ArrayList<>(rankedCards);
        }

        @Override
        public int compareTo(HandValue other) {
            int rankCompare = this.handRank.compareTo(other.handRank);
            if (rankCompare != 0) return rankCompare;

            for (int i = 0; i < Math.min(this.rankedCards.size(), other.rankedCards.size()); i++) {
                int cmp = this.rankedCards.get(i).compareTo(other.rankedCards.get(i));
                if (cmp != 0) return cmp;
            }
            return 0;
        }

        @Override
        public String toString() {
            return handRank + " " + rankedCards;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            HandValue handValue = (HandValue) o;
            return handRank == handValue.handRank && Objects.equals(rankedCards, handValue.rankedCards);
        }

        @Override
        public int hashCode() {
            return Objects.hash(handRank, rankedCards);
        }
    }

    public static HandValue evaluateHand(List<Card> holeCards, List<Card> communityCards) {
        List<Card> allCards = new ArrayList<>();
        allCards.addAll(holeCards);
        allCards.addAll(communityCards);
        return evaluate(allCards);
    }

    private static HandValue evaluate(List<Card> cards) {
        // Generate all 5-card combinations
        List<List<Card>> combinations = getCombinations(cards, HAND_SIZE);

        HandValue bestOverallHand = null;

        for (List<Card> combination : combinations) {
            HandValue currentHand = evaluateFiveCardHand(combination);
            if (bestOverallHand == null || currentHand.compareTo(bestOverallHand) > 0) {
                bestOverallHand = currentHand;
            }
        }
        return bestOverallHand;
    }

    // Helper to get all combinations of 5 cards from a larger set
    private static List<List<Card>> getCombinations(List<Card> cards, int k) {
        List<List<Card>> combinations = new ArrayList<>();
        if (k == 0) {
            combinations.add(new ArrayList<>());
            return combinations;
        }
        if (cards.isEmpty()) {
            return combinations;
        }

        Card head = cards.get(0);
        List<Card> tail = cards.subList(1, cards.size());

        for (List<Card> combo : getCombinations(tail, k - 1)) {
            combo.add(0, head);
            combinations.add(combo);
        }
        combinations.addAll(getCombinations(tail, k));
        return combinations;
    }


    // Evaluates a specific 5-card hand
    private static HandValue evaluateFiveCardHand(List<Card> hand) {
        hand.sort(Comparator.comparing(Card::getRank).reversed()); // Sort for easier evaluation

        Map<Card.Rank, Long> rankCounts = hand.stream()
                .collect(Collectors.groupingBy(Card::getRank, Collectors.counting()));
        Map<Card.Suit, Long> suitCounts = hand.stream()
                .collect(Collectors.groupingBy(Card::getSuit, Collectors.counting()));

        List<Card.Rank> sortedRanks = hand.stream()
                .map(Card::getRank)
                .sorted(Collections.reverseOrder())
                .collect(Collectors.toList());

        boolean isFlush = suitCounts.values().stream().anyMatch(count -> count >= HAND_SIZE);
        boolean isStraight = isStraight(sortedRanks);

        // Royal Flush
        if (isStraight && isFlush && sortedRanks.get(0) == Card.Rank.ACE && sortedRanks.get(1) == Card.Rank.KING) {
            return new HandValue(HandRank.ROYAL_FLUSH, sortedRanks);
        }
        // Straight Flush
        if (isStraight && isFlush) {
            return new HandValue(HandRank.STRAIGHT_FLUSH, sortedRanks);
        }
        // Four of a Kind
        if (rankCounts.containsValue(4L)) {
            Card.Rank quadRank = rankCounts.entrySet().stream().filter(e -> e.getValue() == 4L).map(Map.Entry::getKey).findFirst().get();
            List<Card.Rank> kickers = sortedRanks.stream().filter(r -> r != quadRank).limit(1).collect(Collectors.toList());
            List<Card.Rank> ranks = new ArrayList<>();
            ranks.add(quadRank);
            ranks.addAll(kickers);
            return new HandValue(HandRank.FOUR_OF_A_KIND, ranks);
        }
        // Full House
        if (rankCounts.containsValue(3L) && rankCounts.containsValue(2L)) {
            Card.Rank tripRank = rankCounts.entrySet().stream().filter(e -> e.getValue() == 3L).map(Map.Entry::getKey).max(Comparator.naturalOrder()).get();
            Card.Rank pairRank = rankCounts.entrySet().stream().filter(e -> e.getValue() == 2L).map(Map.Entry::getKey).max(Comparator.naturalOrder()).get();
            return new HandValue(HandRank.FULL_HOUSE, Arrays.asList(tripRank, pairRank));
        }
        // Flush
        if (isFlush) {
            return new HandValue(HandRank.FLUSH, sortedRanks);
        }
        // Straight
        if (isStraight) {
            return new HandValue(HandRank.STRAIGHT, sortedRanks);
        }
        // Three of a Kind
        if (rankCounts.containsValue(3L)) {
            Card.Rank tripRank = rankCounts.entrySet().stream().filter(e -> e.getValue() == 3L).map(Map.Entry::getKey).findFirst().get();
            List<Card.Rank> kickers = sortedRanks.stream().filter(r -> r != tripRank).limit(2).collect(Collectors.toList());
            List<Card.Rank> ranks = new ArrayList<>();
            ranks.add(tripRank);
            ranks.addAll(kickers);
            return new HandValue(HandRank.THREE_OF_A_KIND, ranks);
        }
        // Two Pair
        long numPairs = rankCounts.values().stream().filter(count -> count == 2L).count();
        if (numPairs >= 2) {
            List<Card.Rank> pairRanks = rankCounts.entrySet().stream()
                    .filter(e -> e.getValue() == 2L)
                    .map(Map.Entry::getKey)
                    .sorted(Collections.reverseOrder())
                    .limit(2)
                    .collect(Collectors.toList());
            List<Card.Rank> kickers = sortedRanks.stream()
                    .filter(r -> !pairRanks.contains(r))
                    .limit(1)
                    .collect(Collectors.toList());
            List<Card.Rank> ranks = new ArrayList<>();
            ranks.addAll(pairRanks);
            ranks.addAll(kickers);
            return new HandValue(HandRank.TWO_PAIR, ranks);
        }
        // One Pair
        if (rankCounts.containsValue(2L)) {
            Card.Rank pairRank = rankCounts.entrySet().stream().filter(e -> e.getValue() == 2L).map(Map.Entry::getKey).findFirst().get();
            List<Card.Rank> kickers = sortedRanks.stream().filter(r -> r != pairRank).limit(3).collect(Collectors.toList());
            List<Card.Rank> ranks = new ArrayList<>();
            ranks.add(pairRank);
            ranks.addAll(kickers);
            return new HandValue(HandRank.ONE_PAIR, ranks);
        }
        // High Card
        return new HandValue(HandRank.HIGH_CARD, sortedRanks);
    }

    private static boolean isStraight(List<Card.Rank> sortedRanks) {
        // Check for regular straight
        boolean regularStraight = true;
        for (int i = 0; i < sortedRanks.size() - 1; i++) {
            if (sortedRanks.get(i).ordinal() != sortedRanks.get(i + 1).ordinal() + 1) {
                regularStraight = false;
                break;
            }
        }
        if (regularStraight) return true;

        // Check for A-5 straight (Ace, 5, 4, 3, 2)
        if (sortedRanks.contains(Card.Rank.ACE) && sortedRanks.contains(Card.Rank.FIVE) &&
                sortedRanks.contains(Card.Rank.FOUR) && sortedRanks.contains(Card.Rank.THREE) &&
                sortedRanks.contains(Card.Rank.TWO)) {
            return true;
        }
        return false;
    }
}