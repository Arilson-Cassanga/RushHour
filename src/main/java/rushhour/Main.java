
package rushhour;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        // Create players
        Player human = new Player("Human", "A", 2, 12);
        Player machine = new Player("Machine", "B", 4, -1);

        // Create the board
        Board board = new Board(6, 12);

        // Create vehicles
        Vehicle carA = new Vehicle("A", 2, 2, 2, Orientation.HORIZONTAL);
        Vehicle carB = new Vehicle("B", 4, 3, 2, Orientation.HORIZONTAL);
        Vehicle carC = new Vehicle("C", 0, 7, 2, Orientation.VERTICAL);
        Vehicle carD = new Vehicle("D", 4, 7, 2, Orientation.HORIZONTAL);

        // Add vehicles to the board
        board.addVehicle(carA);
        board.addVehicle(carB);
        board.addVehicle(carC);
        board.addVehicle(carD);

        // Connect players to the board
        board.setPlayers(human, machine);

        // Display initial board
        board.display();

        // Display menu
        int choice = 0;

        while (choice != 4) {

            choice = showMenu(scanner);

            if (choice == 1) {

                playGame(board, scanner);

            } else if (choice == 2) {

                boardEditor(board, scanner);

            } else if (choice == 3) {

                showInstructions();

            } else if (choice == 4) {

                System.out.println("Goodbye!");
            }
        }

        scanner.close();
    }

    // Main menu
    public static int showMenu(Scanner scanner) {

        while (true) {

            System.out.println("\n======================");
            System.out.println("       RUSH HOUR");
            System.out.println("======================");

            System.out.println("1. Start Game");
            System.out.println("2. Board Editor");
            System.out.println("3. Instructions");
            System.out.println("4. Exit");

            System.out.print("\nChoose an option: ");

            String input = scanner.nextLine().trim();

            if (input.equals("1")) {
                return 1;

            } else if (input.equals("2")) {
                return 2;

            } else if (input.equals("3")) {
                return 3;

            } else if (input.equals("4")) {
                return 4;

            } else {
                System.out.println("Invalid option! Please choose 1, 2, 3 or 4.");
            }
        }
    }

    // Instructions
    public static void showInstructions() {

        System.out.println("\nINSTRUCTIONS");
        System.out.println("-------------");

        System.out.println("The board contains two Hero Cars.");
        System.out.println("Human controls Hero Car A.");
        System.out.println("Machine controls Hero Car B.");

        System.out.println("Human's exit is on the right.");
        System.out.println("Machine's exit is on the left.");

        System.out.println("You can move any vehicle.");
        System.out.println("Vehicles cannot overlap or rotate.");
        System.out.println("Enter the vehicle ID and movement steps.");

        System.out.println("Enter Q during the game to return to the menu.");
    }

    // Play game


    public static void playGame(Board board, Scanner scanner) {

        board.resetBoard();

        MachinePlayer machine = new MachinePlayer();

        while (!board.hasWon()) {

            board.display();
            board.showVehicleIds();

            System.out.println("\n--- HUMAN TURN ---");

            String id;
            Vehicle vehicle;

            // Keep asking until a valid vehicle ID is entered
            while (true) {

                System.out.print("Enter vehicle ID (or Q to quit): ");
                id = scanner.nextLine().trim();

                if (id.equalsIgnoreCase("Q")) {
                    break;
                }

                vehicle = board.findVehicle(id);

                if (vehicle == null) {
                    System.out.println("Vehicle not found! Try again.");
                    System.out.println();
                    continue;
                }

                break;
            }

            if (id.equalsIgnoreCase("Q")) {
                break;
            }

            System.out.print("Enter movement steps: ");
            int steps = Integer.parseInt(scanner.nextLine());

            boolean moved = board.moveVehicle(id, steps);

            if (!moved) {
                continue;
            }

            if (board.hasWon()) {
                break;
            }

            System.out.println("\n--- MACHINE TURN ---");

            machine.makeMove(board);

            if (board.hasWon()) {
                break;
            }
        }

        if (board.hasWon()) {
            System.out.println("\nWinner: " + board.getWinnerName());
        }
    }








    // Board editor
    public static void boardEditor(Board board, Scanner scanner) {

        int choice = 0;

        while (choice != 3) {

            System.out.println("\n======================");
            System.out.println("      BOARD EDITOR");
            System.out.println("======================");

            System.out.println("1. Add Vehicle");
            System.out.println("2. Remove Vehicle");
            System.out.println("3. Return to Main Menu");

            System.out.print("\nChoose an option: ");

            String input = scanner.nextLine();

            try {
                choice = Integer.parseInt(input);

            } catch (NumberFormatException e) {

                System.out.println("Please enter a valid number!");
                continue;
            }

            if (choice == 1) {

                // Add vehicle
                System.out.print("Enter vehicle ID: ");
                String id = scanner.nextLine().trim();

                if (id.isEmpty()) {
                    System.out.println("Vehicle ID cannot be empty!");
                    continue;
                }

                // Check duplicate ID
                if (board.findVehicle(id) != null) {
                    System.out.println("Vehicle ID already exists!");
                    continue;
                }

                System.out.print("Enter starting row: ");

                int row;

                try {
                    row = Integer.parseInt(scanner.nextLine());

                } catch (NumberFormatException e) {

                    System.out.println("Invalid row!");
                    continue;
                }

                System.out.print("Enter starting column: ");

                int column;

                try {
                    column = Integer.parseInt(scanner.nextLine());

                } catch (NumberFormatException e) {

                    System.out.println("Invalid column!");
                    continue;
                }

                System.out.print("Enter vehicle length: ");

                int length;

                try {
                    length = Integer.parseInt(scanner.nextLine());

                } catch (NumberFormatException e) {

                    System.out.println("Invalid length!");
                    continue;
                }

                System.out.print("Enter orientation (HORIZONTAL/VERTICAL): ");

                String orientationInput = scanner.nextLine().trim().toUpperCase();

                Orientation orientation;

                try {
                    orientation = Orientation.valueOf(orientationInput);

                } catch (IllegalArgumentException e) {
                    System.out.println("Invalid orientation!");
                    continue;
                }

                Vehicle vehicle = new Vehicle(
                        id, row, column, length, orientation
                );

                board.addVehicle(vehicle);



            } else if (choice == 2) {

                // Remove vehicle
                System.out.print("Enter vehicle ID to remove: ");

                String id = scanner.nextLine().trim();

                board.removeVehicle(id);

            } else if (choice == 3) {

                System.out.println("Returning to main menu...");

            } else {

                System.out.println("Invalid option!");
            }

            if (choice != 3) {

                System.out.println("\nCurrent board:");
                board.display();

                System.out.println("\nAvailable vehicles:");
                board.showVehicleIds();
            }
        }
    }
}

