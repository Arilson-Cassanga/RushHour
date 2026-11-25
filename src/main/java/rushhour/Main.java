
package rushhour;

import java.sql.Timestamp;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        // Test database connection
        try (java.sql.Connection connection =
                     DatabaseConnection.getConnection()) {

            //for test
            //System.out.println("Connected to RushHour database!");

        } catch (java.sql.SQLException e) {
            System.out.println("Database connection failed!");
            e.printStackTrace();
        }

        Scanner scanner = new Scanner(System.in);

        // Create players
        Player human = new Player("Human", "A", 2, 12);
        Player machine = new Player("Machine", "B", 4, -1);

        // Create board
        Board board = new Board(6, 12);

        // Connect players to board
        board.setPlayers(human, machine);

        // Load default board configuration
        boolean loaded = board.loadBoard("boards/default.txt");

        // Create default board if loading fails
        if (!loaded) {

            System.out.println("Loading default board configuration...");

            Vehicle carA = new Vehicle(
                    "A", 2, 2, 2, Orientation.HORIZONTAL);

            Vehicle carB = new Vehicle(
                    "B", 4, 3, 2, Orientation.HORIZONTAL);

            Vehicle carC = new Vehicle(
                    "C", 0, 7, 2, Orientation.VERTICAL);

            Vehicle carD = new Vehicle(
                    "D", 4, 7, 2, Orientation.HORIZONTAL);

            board.addVehicle(carA);
            board.addVehicle(carB);
            board.addVehicle(carC);
            board.addVehicle(carD);
        }

        // Save initial board configuration
        board.saveStartingConfiguration();

        board.display();

        // Main menu
        int choice = 0;

        while (choice != 4) {

            choice = showMenu(scanner);

            if (choice == 1) {

                playGame(board, scanner);

            } else if (choice == 2) {

                board = boardEditor(board, scanner);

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
                System.out.println(
                        "Invalid option! Please choose 1, 2, 3 or 4.");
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

        // Restore the starting board before a new game
        board.resetBoard();

        // Record game starting time
        Timestamp startedAt =
                new Timestamp(System.currentTimeMillis());

        // Save the starting board configuration
        BoardRepository boardRepository = new BoardRepository();

        int configurationId;

        try {
            configurationId =
                    boardRepository.saveBoard(board, "Game Board");

            System.out.println("Game configuration saved!");

        } catch (java.sql.SQLException e) {
            System.out.println("Could not save game configuration!");
            e.printStackTrace();
            return;
        }

        MachinePlayer machine = new MachinePlayer();

        while (!board.hasWon()) {

            board.display();
            board.showVehicleIds();

            System.out.println("\n--- HUMAN TURN ---");

            String id;
            Vehicle vehicle;

            while (true) {

                System.out.print("Enter vehicle ID (or Q to quit): ");
                id = scanner.nextLine().trim();

                if (id.equalsIgnoreCase("Q")) {
                    break;
                }

                vehicle = board.findVehicle(id);

                if (vehicle == null) {
                    System.out.println("Vehicle not found! Try again.");
                    continue;
                }

                break;
            }

            if (id.equalsIgnoreCase("Q")) {
                break;
            }

            System.out.print("Enter movement steps: ");

            int steps;

            try {
                steps = Integer.parseInt(scanner.nextLine());

            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number!");
                continue;
            }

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

        // Save game result if a player has won
        if (board.hasWon()) {

            String winner = board.getWinnerName();

            System.out.println("\nWinner: " + winner);

            Timestamp finishedAt =
                    new Timestamp(System.currentTimeMillis());

            GameRepository gameRepository = new GameRepository();

            try {
                gameRepository.saveGame(
                        configurationId,
                        "Human",
                        "Machine",
                        winner.toUpperCase(),
                        startedAt,
                        finishedAt
                );

            } catch (java.sql.SQLException e) {
                System.out.println("Could not save game history!");
                e.printStackTrace();
            }
        }
    }

    // Board editor
    public static Board boardEditor(Board board, Scanner scanner) {

        int choice = 0;

        while (choice != 5) {

            System.out.println("\n======================");
            System.out.println("      BOARD EDITOR");
            System.out.println("======================");

            System.out.println("1. Add Vehicle");
            System.out.println("2. Remove Vehicle");
            System.out.println("3. Save Board to File");
            System.out.println("4. Load Board from File");
            System.out.println("5. Return to Main Menu");
            System.out.println("6. Save Board to Database");
            System.out.println("7. Load Board from Database");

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

                System.out.print(
                        "Enter orientation (HORIZONTAL/VERTICAL): ");

                String orientationInput =
                        scanner.nextLine().trim().toUpperCase();

                Orientation orientation;

                try {
                    orientation = Orientation.valueOf(orientationInput);

                } catch (IllegalArgumentException e) {
                    System.out.println("Invalid orientation!");
                    continue;
                }

                Vehicle vehicle = new Vehicle(
                        id, row, column, length, orientation);

                board.addVehicle(vehicle);

            } else if (choice == 2) {

                // Remove vehicle
                System.out.print("Enter vehicle ID to remove: ");

                String id = scanner.nextLine().trim();

                board.removeVehicle(id);

            } else if (choice == 3) {

                // Save board to file
                board.saveBoard("boards/custom-board.txt");
                System.out.println("Board save operation completed.");

            } else if (choice == 4) {

                // Load board from file
                boolean loaded = board.loadBoard("boards/custom-board.txt");

                if (loaded) {
                    System.out.println("Board loaded successfully!");
                }

            } else if (choice == 5) {

                // Save current board as starting configuration
                board.saveStartingConfiguration();

                System.out.println("Returning to Main Menu...");

            } else if (choice == 6) {

                // Save board to PostgreSQL
                BoardRepository repository = new BoardRepository();

                try {
                    int id = repository.saveBoard(board, "Custom Board");

                    System.out.println(
                            "Board saved to database! ID: " + id);

                } catch (java.sql.SQLException e) {
                    System.out.println("Could not save board!");
                    e.printStackTrace();
                }

            } else if (choice == 7) {

                // Load board from PostgreSQL
                System.out.print("Enter configuration ID: ");

                int id;

                try {
                    id = Integer.parseInt(scanner.nextLine());

                } catch (NumberFormatException e) {
                    System.out.println("Invalid configuration ID!");
                    continue;
                }

                BoardRepository repository = new BoardRepository();

                try {
                    Board loadedBoard = repository.loadBoard(id);

                    if (loadedBoard != null) {
                        board = loadedBoard;

                        System.out.println(
                                "Database board loaded successfully!");

                        board.display();
                    }

                } catch (java.sql.SQLException e) {
                    System.out.println("Could not load board from database!");
                    e.printStackTrace();
                }

            } else {

                System.out.println("Invalid option!");
            }

            if (choice != 5) {

                System.out.println("\nCurrent board:");
                board.display();

                System.out.println("\nAvailable vehicles:");
                board.showVehicleIds();
            }
        }

        return board;
    }
}
