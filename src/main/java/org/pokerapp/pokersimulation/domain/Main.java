package org.pokerapp.pokersimulation.domain;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        Deck deck = new Deck();

        // Player 1's hand: Ace of Hearts and King of Hearts
        Card player1Card1 = new Card(Card.Rank.ACE, Card.Suit.HEARTS);
        Card player1Card2 = new Card(Card.Rank.KING, Card.Suit.HEARTS);

        // Player 2's hand: Queen of Clubs and Queen of Diamonds
        Card player2Card1 = new Card(Card.Rank.QUEEN, Card.Suit.CLUBS);
        Card player2Card2 = new Card(Card.Rank.QUEEN, Card.Suit.DIAMONDS);

        // Board cards: Queen of Hearts, Jack of Hearts, Ten of Hearts, Nine of Hearts, Eight of Hearts
        List<Card> initialBoardCards = Arrays.asList(
                new Card(Card.Rank.QUEEN, Card.Suit.HEARTS),  // Queen of Hearts
                new Card(Card.Rank.JACK, Card.Suit.HEARTS),   // Jack of Hearts
                new Card(Card.Rank.TEN, Card.Suit.HEARTS),    // Ten of Hearts
                new Card(Card.Rank.NINE, Card.Suit.HEARTS),   // Nine of Hearts
                new Card(Card.Rank.EIGHT, Card.Suit.HEARTS)   // Eight of Hearts
        );

        // Remove predefined cards from the deck
        List<Card> predefinedCards = new ArrayList<>();
        predefinedCards.add(player1Card1);
        predefinedCards.add(player1Card2);
        predefinedCards.add(player2Card1);
        predefinedCards.add(player2Card2);
        predefinedCards.addAll(initialBoardCards);

        deck.removeCards(predefinedCards);

        // Set up players
        List<Player> players = new ArrayList<>();

        // Set Player 1's hand
        Player player1 = new Player();
        player1.receiveCard(player1Card1);
        player1.receiveCard(player1Card2);
        players.add(player1);

        // Set Player 2's hand
        Player player2 = new Player();
        player2.receiveCard(player2Card1);
        player2.receiveCard(player2Card2);
        players.add(player2);

        // Set up the board
        Board board = new Board();
        board.addCards(initialBoardCards);

        // Print Player hands and board cards
        for (int i = 0; i < players.size(); i++) {
            System.out.println("Player " + (i + 1) + " cards: " + players.get(i).getCards());
        }
        System.out.println("Board cards: " + board.getCards());

        // Evaluate each player's hand
        List<org.example.domain.HandEvaluator.HandValue> handValues = new ArrayList<>();
        for (Player player : players) {
            handValues.add(org.example.domain.HandEvaluator.evaluateHand(player.getCards(), board.getCards()));
        }

        // Print hand evaluations
        for (int i = 0; i < players.size(); i++) {
            System.out.println("Player " + (i + 1) + " hand: " + handValues.get(i));
        }

        // Determine the best hand
        org.example.domain.HandEvaluator.HandValue bestHand = Collections.max(handValues);
        List<Integer> winners = new ArrayList<>();
        for (int i = 0; i < handValues.size(); i++) {
            if (handValues.get(i).compareTo(bestHand) == 0) {
                winners.add(i + 1);
            }
        }

        // Print the winner or if it's a tie
        if (winners.size() > 1) {
            System.out.println("It's a tie between players: " + winners);
        } else {
            System.out.println("Player " + winners.get(0) + " wins!");
        }

        // Simulate game for 10000 rounds and print win rates
        double[] results = MonteCarloSimulator.simulate(players, board, 10000);
        for (int i = 0; i < players.size(); i++) {
            System.out.printf("Player %d win rate: %.2f%%\n", i + 1, results[i] * 100);
        }
        System.out.printf("Tie rate: %.2f%%\n", results[players.size()] * 100);
    }
}
