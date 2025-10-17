package org.pokerapp.pokersimulation.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;


@ExtendWith(MockitoExtension.class)
public class MonteCarloSimulatorTest {

    @Test
    public void playerWithThreeOfAKindShouldWinOverHighCard() {
        // Player 1: Three of a Kind
        Player player1 = new Player();
        player1.receiveCard(new Card(Card.Rank.NINE, Card.Suit.SPADES));
        player1.receiveCard(new Card(Card.Rank.NINE, Card.Suit.DIAMONDS));

        // Player 2: High Card
        Player player2 = new Player();
        player2.receiveCard(new Card(Card.Rank.TWO, Card.Suit.SPADES));
        player2.receiveCard(new Card(Card.Rank.SEVEN, Card.Suit.DIAMONDS));

        List<Player> players = List.of(player1, player2);

        // Partial board with three cards (Flop)
        Board board = new Board();
        board.addCard(new Card(Card.Rank.KING, Card.Suit.HEARTS));
        board.addCard(new Card(Card.Rank.NINE, Card.Suit.CLUBS));
        board.addCard(new Card(Card.Rank.THREE, Card.Suit.DIAMONDS));

        // Run Monte Carlo simulation
        int simulations = 1000;
        double[] results = MonteCarloSimulator.simulate(players, board, simulations);

        // Determine which player has the highest probability
        int winnerIndex = 0;
        double maxProb = results[0];
        for (int i = 1; i < players.size(); i++) {
            if (results[i] > maxProb) {
                maxProb = results[i];
                winnerIndex = i;
            }
        }

        assert winnerIndex == 0 : "Expected Player 1 to win over Player2";
    }
    @Test
    public void playerWithFullHouseShouldWinOverTwoPair() {
        // Player 1: Full House
        Player player1 = new Player();
        player1.receiveCard(new Card(Card.Rank.NINE, Card.Suit.SPADES));
        player1.receiveCard(new Card(Card.Rank.NINE, Card.Suit.DIAMONDS));

        // Player 2: Two Pair
        Player player2 = new Player();
        player2.receiveCard(new Card(Card.Rank.NINE, Card.Suit.HEARTS));
        player2.receiveCard(new Card(Card.Rank.THREE, Card.Suit.HEARTS));

        List<Player> players = List.of(player1, player2);

        Board board = new Board();
        board.addCard(new Card(Card.Rank.NINE, Card.Suit.CLUBS));
        board.addCard(new Card(Card.Rank.KING, Card.Suit.CLUBS));
        board.addCard(new Card(Card.Rank.KING, Card.Suit.DIAMONDS));
        board.addCard(new Card(Card.Rank.TWO, Card.Suit.SPADES));
        board.addCard(new Card(Card.Rank.FOUR, Card.Suit.HEARTS));

        // Run Monte Carlo simulation
        int simulations = 1000;
        double[] results = MonteCarloSimulator.simulate(players, board, simulations);

        // Player 1 should win
        assert results[0] == 1.0 : "Expected Player 1 (Full House) to win over Player 2 (Two Pair)";

    }

    @Test
    public void playerWithFlushShouldWinOverStraight() {
        // Player 1: Straight
        Player player1 = new Player();
        player1.receiveCard(new Card(Card.Rank.EIGHT, Card.Suit.SPADES));
        player1.receiveCard(new Card(Card.Rank.NINE, Card.Suit.DIAMONDS));

        // Player 2: Flush
        Player player2 = new Player();
        player2.receiveCard(new Card(Card.Rank.TWO, Card.Suit.HEARTS));
        player2.receiveCard(new Card(Card.Rank.SEVEN, Card.Suit.HEARTS));

        List<Player> players = List.of(player1, player2);

        Board board = new Board();
        board.addCard(new Card(Card.Rank.TEN, Card.Suit.CLUBS));
        board.addCard(new Card(Card.Rank.JACK, Card.Suit.CLUBS));
        board.addCard(new Card(Card.Rank.QUEEN, Card.Suit.SPADES));
        board.addCard(new Card(Card.Rank.FOUR, Card.Suit.HEARTS));
        board.addCard(new Card(Card.Rank.KING, Card.Suit.HEARTS));
        board.addCard(new Card(Card.Rank.ACE, Card.Suit.HEARTS));

        // Run Monte Carlo simulation
        int simulations = 1000;
        double[] results = MonteCarloSimulator.simulate(players, board, simulations);

        // Player 2 should have the highest win probability
        assert results[1] == 1.0 : "Expected Player 2 (Flush) to win over Player 1 (Straight)";

    }

    @Test
    public void playerWithRoyalFlushShouldWinOverAll() {
        // Player 1: Straight
        Player player1 = new Player();
        player1.receiveCard(new Card(Card.Rank.EIGHT, Card.Suit.CLUBS));
        player1.receiveCard(new Card(Card.Rank.NINE, Card.Suit.DIAMONDS));

        // Player 2: Flush
        Player player2 = new Player();
        player2.receiveCard(new Card(Card.Rank.TWO, Card.Suit.HEARTS));
        player2.receiveCard(new Card(Card.Rank.SEVEN, Card.Suit.HEARTS));

        // Player 3: Royal Flush
        Player player3 = new Player();
        player3.receiveCard(new Card(Card.Rank.TEN, Card.Suit.SPADES));
        player3.receiveCard(new Card(Card.Rank.JACK, Card.Suit.SPADES));

        List<Player> players = List.of(player1, player2, player3);

        // Board setup
        Board board = new Board();
        board.addCard(new Card(Card.Rank.QUEEN, Card.Suit.SPADES));
        board.addCard(new Card(Card.Rank.KING, Card.Suit.SPADES));
        board.addCard(new Card(Card.Rank.ACE, Card.Suit.SPADES));
        board.addCard(new Card(Card.Rank.THREE, Card.Suit.CLUBS));
        board.addCard(new Card(Card.Rank.FOUR, Card.Suit.HEARTS));

        // Run Monte Carlo simulation
        int simulations = 1000;
        double[] results = MonteCarloSimulator.simulate(players, board, simulations);

        // Player 3 should have the highest win probability
        assert results[2] == 1.0 : "Expected Player 3 (Royal Flush) ";

    }
    @Test
    public void playersWithSameHandShouldTie() {
        // Player 1: Pair of Kings
        Player player1 = new Player();
        player1.receiveCard(new Card(Card.Rank.KING, Card.Suit.SPADES));
        player1.receiveCard(new Card(Card.Rank.TEN, Card.Suit.CLUBS));

        // Player 2: Pair of Kings (same as Player 1)
        Player player2 = new Player();
        player2.receiveCard(new Card(Card.Rank.KING, Card.Suit.HEARTS));
        player2.receiveCard(new Card(Card.Rank.TEN, Card.Suit.DIAMONDS));

        List<Player> players = List.of(player1, player2);

        // Board cards to make the pair the best hand
        Board board = new Board();
        board.addCard(new Card(Card.Rank.KING, Card.Suit.DIAMONDS)); // Gives both players a Pair of Kings
        board.addCard(new Card(Card.Rank.TWO, Card.Suit.CLUBS));
        board.addCard(new Card(Card.Rank.THREE, Card.Suit.HEARTS));
        board.addCard(new Card(Card.Rank.FOUR, Card.Suit.SPADES));
        board.addCard(new Card(Card.Rank.FIVE, Card.Suit.HEARTS));

        // Run Monte Carlo simulation
        int simulations = 1000;
        double[] results = MonteCarloSimulator.simulate(players, board, simulations);

        // The last element of results array represents ties
        double tieProbability = results[players.size()]; // last index = tie

        // Assert that there is a tie
        assert tieProbability == 1.0 : "Expected a tie between Player 1 and Player 2";
    }

    @Test
    public void playerThreeShouldWinWithStraightFlush() {
        // Player 1: Four of a Kind
        Player player1 = new Player();
        player1.receiveCard(new Card(Card.Rank.QUEEN, Card.Suit.CLUBS));
        player1.receiveCard(new Card(Card.Rank.QUEEN, Card.Suit.HEARTS));

        // Player 2: Full House
        Player player2 = new Player();
        player2.receiveCard(new Card(Card.Rank.KING, Card.Suit.SPADES));
        player2.receiveCard(new Card(Card.Rank.TEN, Card.Suit.DIAMONDS));

        // Player 3: Straight Flush
        Player player3 = new Player();
        player3.receiveCard(new Card(Card.Rank.FIVE, Card.Suit.SPADES));
        player3.receiveCard(new Card(Card.Rank.SIX, Card.Suit.SPADES));

        // Player 4: Flush
        Player player4 = new Player();
        player4.receiveCard(new Card(Card.Rank.TWO, Card.Suit.HEARTS));
        player4.receiveCard(new Card(Card.Rank.SEVEN, Card.Suit.HEARTS));

        // Player 5: Straight
        Player player5 = new Player();
        player5.receiveCard(new Card(Card.Rank.THREE, Card.Suit.DIAMONDS));
        player5.receiveCard(new Card(Card.Rank.FOUR, Card.Suit.DIAMONDS));

        List<Player> players = List.of(player1, player2, player3, player4, player5);

        // Board setup
        Board board = new Board();
        board.addCard(new Card(Card.Rank.SEVEN, Card.Suit.SPADES));
        board.addCard(new Card(Card.Rank.EIGHT, Card.Suit.SPADES));
        board.addCard(new Card(Card.Rank.NINE, Card.Suit.SPADES));
        board.addCard(new Card(Card.Rank.KING, Card.Suit.CLUBS));
        board.addCard(new Card(Card.Rank.TEN, Card.Suit.HEARTS));

        // Run Monte Carlo simulation
        int simulations = 1000;
        double[] results = MonteCarloSimulator.simulate(players, board, simulations);

        // Player 3 should have the highest win probability
        assert results[2] == 1.0 : "Expected Player 3 to win with Straight Flush over all other players";
    }

}
