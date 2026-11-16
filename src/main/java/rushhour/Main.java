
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
        int choice = 0 ;

        while (choice != 3) {

            choice = showMenu(scanner);

            if (choice == 1) {

                playGame(board, scanner);

            } else if (choice == 3) {

                System.out.println("Goodbye!");
            }
        }

    }



    public static int showMenu(Scanner scanner) {

        while (true) {

            System.out.println("\n======================");
            System.out.println("       RUSH HOUR");
            System.out.println("======================");

            System.out.println("1. Start Game");
            System.out.println("2. Instructions");
            System.out.println("3. Exit");

            System.out.print("\nChoose an option: ");

            String input = scanner.nextLine().trim();

            if (input.equals("1")) {
                return 1;

            } else if (input.equals("2")) {

                System.out.println("\nINSTRUCTIONS");
                System.out.println("-------------");
                System.out.println("Move vehicles to clear the path.");
                System.out.println("Enter the vehicle ID you want to move.");
                System.out.println("Enter the number of positions to move.");
                System.out.println("Move target vehicle A through the right exit.");
                System.out.println("Enter Q during the game to return to the menu.");

            } else if (input.equals("3")) {
                return 3;

            } else {
                System.out.println("Invalid option! Please choose 1, 2 or 3.");
            }
        }
    }



    public static void playGame(Board board, Scanner scanner) {

        while (!board.hasWon()) {

            System.out.println("\nCurrent board:");
            board.display();


            System.out.println("\nAvailable vehicles:");
            board.showVehicleIds();

            System.out.print("\nEnter vehicle ID (or Q to quit): ");

            String id = scanner.nextLine().trim();

            if (id.equalsIgnoreCase("Q")) {
                System.out.println("Leaving game...");
                return;
            }

            if (board.findVehicle(id) == null) {
                System.out.println("Vehicle not found!");
                continue;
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
