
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

        // Select target vehicle
        board.setTargetVehicle("A");

        // Display menu
        int choice = showMenu(scanner);

        if (choice == 1) {

            playGame(board, scanner);

        } else if (choice == 2) {

            System.out.println("Goodbye!");

        } else {

            System.out.println("Invalid option!");
        }

        scanner.close();
    }


    public static int showMenu(Scanner scanner) {

        System.out.println("\n======================");
        System.out.println("       RUSH HOUR");
        System.out.println("======================");

        System.out.println("1. Start Game");
        System.out.println("2. Exit");

        System.out.print("\nChoose an option: ");

        int choice = Integer.parseInt(scanner.nextLine());

        return choice;
    }


    public static void playGame(Board board, Scanner scanner) {

        while (!board.hasWon()) {

            System.out.println("\nCurrent board:");
            board.display();

            System.out.print("\nEnter vehicle ID (or Q to quit): ");

            String id = scanner.nextLine().trim();

            if (id.equalsIgnoreCase("Q")) {
                System.out.println("Leaving game...");
                return;
            }

            System.out.print("Enter movement steps: ");

            String input = scanner.nextLine();

            int steps;

            try {
                steps = Integer.parseInt(input);

            } catch (NumberFormatException e) {

                System.out.println("Please enter a valid number!");
                continue;
            }

            board.moveVehicle(id, steps);
        }

        System.out.println("\nGAME OVER! YOU WON!");
    }


}
