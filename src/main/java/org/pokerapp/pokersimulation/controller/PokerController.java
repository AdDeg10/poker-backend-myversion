package org.pokerapp.pokersimulation.controller;

import org.pokerapp.pokersimulation.domain.Board;
import org.pokerapp.pokersimulation.domain.MonteCarloSimulator;
import org.pokerapp.pokersimulation.domain.Player;
import org.pokerapp.pokersimulation.util.CardParser;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/poker")
@CrossOrigin(origins = "http://localhost:59317")
public class PokerController {
    @GetMapping("/hello")
    public String hello() {
        return "Hello from Spring Boot Backend!";
    }

    @PostMapping("/simulate-odds")
    public ResponseEntity<PokerSimulationResponse> simulateOdds(@RequestBody PokerSimulationRequest request) {
        try {
            // --- Input Validation ---
            if (request.getPlayerHands() == null || request.getPlayerHands().isEmpty()) {
                return new ResponseEntity<>(
                        new PokerSimulationResponse("Player hands cannot be empty."),
                        HttpStatus.BAD_REQUEST
                );
            }
            if (request.getSimulations() <= 0) {
                return new ResponseEntity<>(
                        new PokerSimulationResponse("Number of simulations must be greater than 0."),
                        HttpStatus.BAD_REQUEST
                );
            }

            // --- Parse Input and Prepare Domain Objects ---
            List<Player> players = new ArrayList<>();
            for (List<String> playerHandStrings : request.getPlayerHands()) {
                if (playerHandStrings == null || playerHandStrings.size() != 2) {
                    return new ResponseEntity<>(
                            new PokerSimulationResponse("Each player must provide exactly 2 hole cards."),
                            HttpStatus.BAD_REQUEST
                    );
                }
                Player player = new Player();
                player.setCards(CardParser.parseCardStrings(playerHandStrings));
                players.add(player);
            }

            Board board = new Board();
            if (request.getBoardCards() != null) {
                board.setCards(CardParser.parseCardStrings(request.getBoardCards()));
                if (board.getCards().size() > 5) {
                    return new ResponseEntity<>(
                            new PokerSimulationResponse("Board cannot have more than 5 cards."),
                            HttpStatus.BAD_REQUEST
                    );
                }
            }

            // --- Run Simulation ---
            double[] results = MonteCarloSimulator.simulate(players, board, request.getSimulations());

            // --- Prepare Response ---
            List<PokerSimulationResponse.PlayerResult> playerResults = new ArrayList<>();
            for (int i = 0; i < players.size(); i++) {
                // convert each player's hole cards back to strings for frontend
                List<String> holeCards = new ArrayList<>();
                players.get(i).getCards().forEach(card -> holeCards.add(card.toString()));

                playerResults.add(
                        new PokerSimulationResponse.PlayerResult(i, holeCards, results[i] * 100) // percentage
                );
            }
            double tieRate = results[players.size()] * 100; // The last index is for ties

            return new ResponseEntity<>(new PokerSimulationResponse(playerResults, tieRate), HttpStatus.OK);


        } catch (IllegalArgumentException e) {
            // Catch errors related to invalid card strings or other parsing issues
            return new ResponseEntity<>(new PokerSimulationResponse("Invalid card format or input: " + e.getMessage()), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            // Catch any other unexpected errors during processing
            e.printStackTrace(); // Log the full stack trace for debugging
            return new ResponseEntity<>(new PokerSimulationResponse("An unexpected internal server error occurred."), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
