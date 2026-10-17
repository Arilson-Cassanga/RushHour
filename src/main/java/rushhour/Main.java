package rushhour;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        // Create the board
        Board board = new Board(6, 12);

        // Create vehicles
        Vehicle carA = new Vehicle("A", 2, 2, 2, Orientation.HORIZONTAL);
        Vehicle carB = new Vehicle("B", 1, 4, 3, Orientation.VERTICAL);
        Vehicle carC = new Vehicle("C", 0, 7, 2, Orientation.VERTICAL);
        Vehicle carD = new Vehicle("D", 4, 7, 2, Orientation.HORIZONTAL);

        // Add vehicles to the board
        board.addVehicle(carA);
        board.addVehicle(carB);
        board.addVehicle(carC);
        board.addVehicle(carD);

        // Select the target vehicle
        board.setTargetVehicle("A");

        System.out.println("\n========================");
        System.out.println("      RUSH HOUR GAME");
        System.out.println("========================");

        System.out.println("\nYour objective is to move vehicle A out through the right exit.");

        // Game loop
        while (!board.hasWon()) {

            System.out.println("\nCurrent board:");
            board.display();

            System.out.print("\nEnter vehicle ID to move (or Q to quit): ");

            String id = scanner.nextLine().trim();

            // Quit the game
            if (id.equalsIgnoreCase("Q")) {
                System.out.println("Game ended.");
                break;
            }

            System.out.print("Enter movement steps: ");

            String input = scanner.nextLine();

            int steps;

            // Convert input into an integer
            try {
                steps = Integer.parseInt(input);

            } catch (NumberFormatException e) {

                System.out.println("Please enter a valid number!");
                continue;
            }

            // Move the selected vehicle
            board.moveVehicle(id, steps);

        }

        if (board.hasWon()) {
            System.out.println("\nCongratulations! You completed the puzzle!");
        }

        scanner.close();
    }



    // manue

    public stact
    1. Start Game
2. Show Instructions
3. Exit
}