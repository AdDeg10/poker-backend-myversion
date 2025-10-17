package org.pokerapp.pokersimulation.domain;

import org.example.domain.HandEvaluator;
import org.example.domain.HandEvaluator.HandValue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MonteCarloSimulator {

    public static double[] simulate(List<Player> players, Board board, int simulations) {

        // ------------------------------
        // Initialize win counters
        // Array size = number of players + 1
        // Last index is reserved for ties
        // ------------------------------
        int[] wins = new int[players.size() + 1];

        // ------------------------------
        // Run the Monte Carlo simulations 'simulations' times
        // ------------------------------
        for (int i = 0; i < simulations; i++) {

            // ------------------------------
            // Create a new shuffled deck for this simulation
            // ------------------------------
            Deck deck = new Deck();

            // ------------------------------
            // Remove known cards from the deck
            // Known cards = players' hole cards + board cards
            // Ensures no duplicate cards appear
            // ------------------------------
            for (Player player : players) {
                deck.removeCards(player.getCards());
            }
            deck.removeCards(board.getCards());

            // ------------------------------
            // Simulate remaining board cards if less than 5
            // Copy existing board cards first, then deal random cards from deck
            // ------------------------------
            Board simulatedBoard = new Board();
            simulatedBoard.addCards(board.getCards());
            while (simulatedBoard.getCards().size() < 5) {
                simulatedBoard.addCard(deck.dealCard());
            }

            // ------------------------------
            // Evaluate best hand for each player using the simulated board
            // ------------------------------
            List<HandValue> handValues = new ArrayList<>();
            for (Player player : players) {
                handValues.add(HandEvaluator.evaluateHand(
                        player.getCards(),
                        simulatedBoard.getCards()
                ));
            }

            // ------------------------------
            // Find the highest-ranking hand among all players
            // ------------------------------
            HandValue bestHand = null;
            if (!handValues.isEmpty()) {
                bestHand = Collections.max(handValues); // Uses compareTo in HandValue
            } else {
                // Skip simulation if no hands exist (should not happen in valid input)
                continue;
            }

            // ------------------------------
            // Identify which players have the best hand
            // Could be multiple players → tie
            // ------------------------------
            List<Integer> winners = new ArrayList<>();
            for (int j = 0; j < handValues.size(); j++) {
                if (handValues.get(j).compareTo(bestHand) == 0) {
                    winners.add(j);
                }
            }

            // ------------------------------
            // Update win/tie counters
            // If multiple winners → increment tie counter
            // Otherwise increment the winning player's counter
            // ------------------------------
            if (winners.size() > 1) {
                wins[players.size()]++; // Tie counter at last index
            } else {
                wins[winners.get(0)]++;
            }
        }

        // ------------------------------
        // Convert raw win counts to probabilities (percentages)
        // Each index represents a player, last index = tie probability
        // ------------------------------
        double[] results = new double[wins.length];
        for (int i = 0; i < results.length; i++) {
            results[i] = (double) wins[i] / simulations;
        }

        // ------------------------------
        // Return probabilities for each player and tie
        // ------------------------------
        return results;
    }
}

//summary
//Initialize win counters.
//Run simulations times:
//Create a deck, remove known cards.
//Complete the board randomly if needed.
//Evaluate each player’s best hand.
//Find the winner(s) and update counts.
//Convert counts → probabilities.
//Return probabilities.
