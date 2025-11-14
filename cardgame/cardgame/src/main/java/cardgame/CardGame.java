package cardgame;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

public class CardGame {
    
    /*
     * At the start of the program we need to ask the user for the amount of players in the game.
     * n needs to be a positive integer, it will keep asking until a valid input is given.
     */
    private static int askForPlayers(Scanner scanner) {
        while (true) { // Infinite loop
            System.out.print("Enter the number of players: ");
            try {
                int n = scanner.nextInt();
                if (n > 0) return n;
                System.out.println("Number of players must be a positive integer.");
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Enter a positive integer.");
                scanner.next();
            }
        }
    }

    /*
     * We need to provide a path of the pack file. Again, it will keep asking until we provide a valid path.
     * The file will then be checked to make sure it has no negative integers.
     * This method returns the values as an array.
     */
    private static List<Integer> loadPack(Path path) throws IOException {
        if (!Files.exists(path)) throw new IOException ("File does not exist.");
        List<Integer> values = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(path.toFile()))) {
            String line;
            int lineNumber = 0;
            while ((line = br.readLine()) != null) { // while there are still lines left to read
                lineNumber++;
                line = line.trim(); // prevents the pack not reading because of an accidental space at the start/end of any line
                if (line.isEmpty()) continue; // similarly, this skips over empty lines

                int v = Integer.parseInt(line);
                if (v < 0 ) throw new NumberFormatException("The file contains at least one negative number");
                values.add(v);
                
            }
        }

        return values;
    }

    // Extention of loadPack(), it just makes sure that theres exactly 8n elements in the pack.
    private static void validatePackSize(List<Integer> values, int n) {
        int expected = 8*n;
        if (values.size() != expected) {
            throw new IllegalArgumentException("Pack must contain exactly " + expected + "integers. Found: " + values.size());
        }
    }
    
    // Combines the previous 2 methods.
    private static List<Integer> askForAndLoadPack(Scanner scanner, int n) throws IOException {
        while (true) { 
            System.out.print("Enter the path of the pack file: ");
            String path = scanner.next();
            try {
                List<Integer> vals = loadPack(Path.of(path));
                validatePackSize(vals, n);
                return vals;
            // These exceptions are the final layer of error handling for the pack
            } catch (IOException e) {
                System.out.println("Could not read file: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid pack: " + e.getMessage());
            }
        }
    }


    /*
     * This method creates and returns a 2d array of the n players hands
     */
    private static List<List<Card>> dealHands(List<Integer> values, int n) {
        List<List<Card>> hands = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            hands.add(new ArrayList<>(4)); // creates n arrays of size 4
        }

        int index = 0;
        // 4 cards need to be given out
        for (int round = 0; round < 4; round++) {
            for (int player = 0; player < n; player++) {
                hands.get(player).add(new Card(values.get(index++)));
            }
        }

        return hands;
    }

    // Fills the decks with the 4n remaining cards.
    private static void fillDecks(List<Integer> remaining, List<Deck> decks) {
        int n = decks.size();
        int d = 0;
        for (int v : remaining) {
            decks.get(d).addCardTOBottom(new Card(v));
            d = (d+1) % n; // This makes sure the cards are distributed in a circulr fashion where d is the deck and n is the number of decks
        }
    }

    
    private static void writeDeckOutputs(List<Deck> decks) {
        for (Deck deck : decks) {
            List<Integer> contents = deck.returnDeckContent();
            StringBuilder line = new StringBuilder("deck" + deck.getId() + " contents:");
            for (int v : contents) line.append(' ').append(v);
            String fileName = "deck" + deck.getId() + "_output.txt";
            try (PrintWriter out = new PrintWriter(new FileWriter(fileName))) {
                out.println(line.toString());
            } catch (IOException e) {
                System.err.println("Failed to write " + fileName + ": " + e.getMessage());
            }
        }
    }


    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            int n = askForPlayers(scanner);
            List<Integer> values = askForAndLoadPack(scanner, n);

            // Builds n decks
            List<Deck> decks = new ArrayList<>();
            for (int i = 1; i <= n; i++) {
                decks.add(new Deck(i));
            }

            GameState gameState = new GameState(decks);

            // Build initial hands (4 cards each) and then fill decks with the rest
            List<List<Card>> hands = dealHands(values, n);
            fillDecks(values.subList(4 * n, 8 * n), decks);

            // Create players with their left/right decks
            List<Player> players = new ArrayList<>();
            for (int i = 1; i <= n; i++) {
                Deck left = decks.get(i - 1);                   // deck i
                Deck right = decks.get(i % n);                  // deck i+1
                List<Card> initialHand = hands.get(i - 1);
                try {
                    players.add(new Player(i, left, right, gameState, initialHand));
                } catch (IOException e) {
                    System.err.println("Failed to open player" + i + "_output.txt: " + e.getMessage());
                    return;
                }
            }

            // Start all player threads
            List<Thread> threads = new ArrayList<>();
            for (Player p : players) {
                Thread t = new Thread(p, "Player-" + p.hashCode());
                threads.add(t);
                t.start();
            }

            // Wait for all players to finish
            for (Thread t : threads) {
                try {
                    t.join();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.err.println("Main thread interrupted while joining.");
                }
            }

            // Write deck outputs
            writeDeckOutputs(decks);

        } catch (IOException e) {
            System.err.println("IO error: " + e.getMessage());
        }
    }
}