package rushhour;
import java.io.FileWriter;
import java.io.IOException;
import java.io.File;
import java.util.Scanner;
import java.util.ArrayList;

public class Board {

    private int rows;
    private int columns;
    private ArrayList<Vehicle> vehicles;
    private Player humanPlayer;
    private Player machinePlayer;
    private ArrayList<Vehicle> startingVehicles;

    // Constructor
    public Board(int rows, int columns) {

        this.rows = rows;
        this.columns = columns;
        this.vehicles = new ArrayList<>();
        this.startingVehicles = new ArrayList<>();
    }

    public int getRows() {
        return rows;
    }

    public int getColumns() {
        return columns;
    }

    public ArrayList<Vehicle> getVehicles() {
        return new ArrayList<>(vehicles);
    }

    public Player getHumanPlayer() {
        return humanPlayer;
    }

    public Player getMachinePlayer() {
        return machinePlayer;
    }

    // Configure both players
    public void setPlayers(Player human, Player machine) {

        if (human == null || machine == null) {
            System.out.println("Invalid players!");
            return;
        }

        this.humanPlayer = human;
        this.machinePlayer = machine;
    }

    // Add vehicle
    public void addVehicle(Vehicle vehicle) {

        if (vehicle == null) {
            System.out.println("Invalid vehicle!");
            return;
        }

        if (vehicle.getId() == null ||
                vehicle.getId().trim().isEmpty()) {
            System.out.println("Vehicle ID cannot be empty!");
            return;
        }

        if (vehicle.getLength() < 2) {
            System.out.println("Vehicle length must be at least 2!");
            return;
        }

        if (vehicle.getOrientation() == null) {
            System.out.println("Invalid vehicle orientation!");
            return;
        }

        // Check duplicate IDs
        for (int i = 0; i < vehicles.size(); i++) {

            Vehicle existingVehicle = vehicles.get(i);

            if (vehicle.getId().equals(existingVehicle.getId())) {
                System.out.println("Vehicle ID already exists!");
                return;
            }
        }

        // Check starting position
        if (vehicle.getRow() < 0 ||
                vehicle.getColumn() < 0 ||
                vehicle.getRow() >= rows ||
                vehicle.getColumn() >= columns) {

            System.out.println("Car is outside the board!");
            return;
        }

        // Check vehicle boundaries
        if (vehicle.getOrientation() == Orientation.HORIZONTAL) {

            if (vehicle.getLength() > columns - vehicle.getColumn()) {
                System.out.println("Car is outside the board!");
                return;
            }

        } else {

            if (vehicle.getLength() > rows - vehicle.getRow()) {
                System.out.println("Car is outside the board!");
                return;
            }
        }

        // Check overlapping vehicles
        for (int i = 0; i < vehicle.getLength(); i++) {

            int newRow = vehicle.getRow();
            int newColumn = vehicle.getColumn();

            if (vehicle.getOrientation() == Orientation.HORIZONTAL) {
                newColumn = newColumn + i;
            } else {
                newRow = newRow + i;
            }

            if (isCellOccupied(newRow, newColumn, null)) {
                System.out.println("Car overlaps another car!");
                return;
            }
        }

        vehicles.add(vehicle);

        System.out.println("Vehicle added successfully!");
    }

    // Check whether a cell is occupied
    private boolean isCellOccupied(int row, int column, String ignoredId) {

        for (int i = 0; i < vehicles.size(); i++) {

            Vehicle vehicle = vehicles.get(i);

            if (ignoredId != null &&
                    vehicle.getId().equals(ignoredId)) {
                continue;
            }

            for (int j = 0; j < vehicle.getLength(); j++) {

                int vehicleRow = vehicle.getRow();
                int vehicleColumn = vehicle.getColumn();

                if (vehicle.getOrientation() == Orientation.HORIZONTAL) {
                    vehicleColumn += j;
                } else {
                    vehicleRow += j;
                }

                if (row == vehicleRow && column == vehicleColumn) {
                    return true;
                }
            }
        }

        return false;
    }

    // Get number of vehicles
    public int getVehicleCount() {
        return vehicles.size();
    }

    // Display vehicle IDs
    public void showVehicleIds() {

        for (int i = 0; i < vehicles.size(); i++) {

            Vehicle vehicle = vehicles.get(i);

            System.out.printf("%-3s - %-10s - Length: %d%n",
                    vehicle.getId(),
                    vehicle.getOrientation(),
                    vehicle.getLength());
        }
    }

    // Display board
    public void display() {

        for (int row = 0; row < rows; row++) {

            for (int column = 0; column < columns; column++) {

                String cell = ".";

                for (int i = 0; i < vehicles.size(); i++) {

                    Vehicle vehicle = vehicles.get(i);

                    if (vehicle.getOrientation() == Orientation.HORIZONTAL) {

                        int lastColumn = vehicle.getColumn()
                                + vehicle.getLength() - 1;

                        if (row == vehicle.getRow() &&
                                column >= vehicle.getColumn() &&
                                column <= lastColumn) {

                            cell = vehicle.getId();
                            break;
                        }

                    } else {

                        int lastRow = vehicle.getRow()
                                + vehicle.getLength() - 1;

                        if (column == vehicle.getColumn() &&
                                row >= vehicle.getRow() &&
                                row <= lastRow) {

                            cell = vehicle.getId();
                            break;
                        }
                    }
                }

                System.out.print(cell + " ");
            }

            System.out.println();
        }
    }

    // Find vehicle by ID
    public Vehicle findVehicle(String id) {

        if (id == null) {
            return null;
        }

        for (int i = 0; i < vehicles.size(); i++) {

            Vehicle vehicle = vehicles.get(i);

            if (vehicle.getId().equals(id)) {
                return vehicle;
            }
        }

        return null;
    }

    // Move vehicle
    public boolean moveVehicle(String id, int steps) {

        Vehicle vehicle = findVehicle(id);

        if (vehicle == null) {
            System.out.println("Vehicle not found!");
            return false;
        }

        if (steps == 0) {
            System.out.println("Movement must be greater than zero!");
            return false;
        }

        int newRow = vehicle.getRow();
        int newColumn = vehicle.getColumn();

        if (vehicle.getOrientation() == Orientation.HORIZONTAL) {
            newColumn += steps;
        } else {
            newRow += steps;
        }

        // Identify the player's Hero Car
        Player player = null;

        if (humanPlayer != null &&
                id.equals(humanPlayer.getHeroVehicleId())) {

            player = humanPlayer;

        } else if (machinePlayer != null &&
                id.equals(machinePlayer.getHeroVehicleId())) {

            player = machinePlayer;
        }

        // Check whether the vehicle is leaving the board
        boolean exiting = false;

        if (vehicle.getOrientation() == Orientation.HORIZONTAL) {

            int lastColumn = newColumn + vehicle.getLength() - 1;

            if (newColumn < 0 || lastColumn >= columns) {

                if (player == null ||
                        newRow != player.getExitRow() ||
                        player.getExitRow() != vehicle.getRow()) {

                    System.out.println("Invalid exit!");
                    return false;
                }

                // Right exit
                if (player.getExitColumn() >= columns) {

                    if (steps <= 0 || newColumn != columns) {
                        System.out.println("Invalid exit!");
                        return false;
                    }

                    exiting = true;

                    // Left exit
                } else if (player.getExitColumn() < 0) {

                    if (steps >= 0 || lastColumn != -1) {
                        System.out.println("Invalid exit!");
                        return false;
                    }

                    exiting = true;

                } else {

                    System.out.println("Invalid exit!");
                    return false;
                }
            }

        } else {

            int lastRow = newRow + vehicle.getLength() - 1;

            if (newRow < 0 || lastRow >= rows) {
                System.out.println("Vehicle is outside the board!");
                return false;
            }
        }

        // Check the movement path
        for (int i = 1; i <= Math.abs(steps); i++) {

            int checkRow = vehicle.getRow();
            int checkColumn = vehicle.getColumn();

            if (vehicle.getOrientation() == Orientation.HORIZONTAL) {

                if (steps > 0) {
                    checkColumn += vehicle.getLength() - 1 + i;
                } else {
                    checkColumn -= i;
                }

            } else {

                if (steps > 0) {
                    checkRow += vehicle.getLength() - 1 + i;
                } else {
                    checkRow -= i;
                }
            }

            // Check only cells inside the board
            if (checkRow >= 0 && checkRow < rows &&
                    checkColumn >= 0 && checkColumn < columns) {

                if (isCellOccupied(checkRow, checkColumn, id)) {
                    System.out.println("Path is blocked!");
                    return false;
                }
            }
        }

        // Update vehicle position
        vehicle.setRow(newRow);
        vehicle.setColumn(newColumn);

        // Check winning condition
        if (exiting && hasWon(player)) {

            System.out.println(player.getName() + " wins!");
            return true;
        }

        System.out.println("Vehicle moved successfully!");
        return true;
    }


    // Check whether a particular player has won
    public boolean hasWon(Player player) {

        if (player == null) {
            return false;
        }

        Vehicle vehicle = findVehicle(player.getHeroVehicleId());

        if (vehicle == null) {
            return false;
        }

        if (vehicle.getOrientation() != Orientation.HORIZONTAL) {
            return false;
        }

        if (vehicle.getRow() != player.getExitRow()) {
            return false;
        }

        // Right exit
        if (player.getExitColumn() >= columns) {
            return vehicle.getColumn() >= columns;
        }

        // Left exit
        if (player.getExitColumn() < 0) {

            int lastColumn = vehicle.getColumn()
                    + vehicle.getLength() - 1;

            return lastColumn < 0;
        }

        return false;
    }

    // Check whether either player has won
    public boolean hasWon() {

        return hasWon(humanPlayer) || hasWon(machinePlayer);
    }

    // Get winner's name
    public String getWinnerName() {

        if (hasWon(humanPlayer)) {
            return humanPlayer.getName();
        }

        if (hasWon(machinePlayer)) {
            return machinePlayer.getName();
        }

        return null;
    }

    // Remove vehicle
    public void removeVehicle(String id) {

        if (id == null || id.trim().isEmpty()) {
            System.out.println("Vehicle ID cannot be empty!");
            return;
        }

        for (int i = 0; i < vehicles.size(); i++) {

            Vehicle vehicle = vehicles.get(i);

            if (vehicle.getId().equals(id)) {

                // Protect both Hero Cars
                if ((humanPlayer != null &&
                        vehicle.getId().equals(humanPlayer.getHeroVehicleId())) ||
                        (machinePlayer != null &&
                                vehicle.getId().equals(machinePlayer.getHeroVehicleId()))) {

                    System.out.println("Cannot remove a Hero Car!");
                    return;
                }

                vehicles.remove(i);

                System.out.println("Vehicle removed successfully!");
                return;
            }
        }

        System.out.println("Vehicle not found!");
    }

    // Save starting configuration
    public void saveStartingConfiguration() {

        startingVehicles.clear();

        for (int i = 0; i < vehicles.size(); i++) {

            Vehicle vehicle = vehicles.get(i);

            Vehicle copy = new Vehicle(
                    vehicle.getId(),
                    vehicle.getRow(),
                    vehicle.getColumn(),
                    vehicle.getLength(),
                    vehicle.getOrientation()
            );

            startingVehicles.add(copy);
        }

        System.out.println("Starting configuration saved!");
    }

    // Reset board
    public void resetBoard() {

        if (startingVehicles.isEmpty()) {
            System.out.println("No starting configuration available!");
            return;
        }

        // Clear current vehicles
        vehicles.clear();

        // Restore original vehicle positions
        for (int i = 0; i < startingVehicles.size(); i++) {

            Vehicle original = startingVehicles.get(i);

            Vehicle copy = new Vehicle(
                    original.getId(),
                    original.getRow(),
                    original.getColumn(),
                    original.getLength(),
                    original.getOrientation()
            );

            vehicles.add(copy);
        }

        System.out.println("Board reset successfully!");
    }

    // Generate all valid moves
    public ArrayList<Move> getAllValidMoves() {

        ArrayList<Move> validMoves = new ArrayList<>();

        for (int i = 0; i < vehicles.size(); i++) {

            Vehicle vehicle = vehicles.get(i);

            int minSteps;
            int maxSteps;

            if (vehicle.getOrientation() == Orientation.HORIZONTAL) {

                minSteps = -(vehicle.getColumn() + vehicle.getLength());
                maxSteps = columns - vehicle.getColumn();

            } else {

                minSteps = -vehicle.getRow();
                maxSteps = rows - vehicle.getRow() - vehicle.getLength();
            }

            for (int steps = minSteps; steps <= maxSteps; steps++) {

                if (steps == 0) {
                    continue;
                }

                if (isValidMove(vehicle.getId(), steps)) {
                    validMoves.add(new Move(vehicle.getId(), steps));
                }
            }
        }

        return validMoves;
    }

    // Check whether a proposed move is valid
    public boolean isValidMove(String id, int steps) {

        Vehicle vehicle = findVehicle(id);

        if (vehicle == null || steps == 0) {
            return false;
        }

        int newRow = vehicle.getRow();
        int newColumn = vehicle.getColumn();

        if (vehicle.getOrientation() == Orientation.HORIZONTAL) {
            newColumn += steps;
        } else {
            newRow += steps;
        }

        // Check horizontal boundaries
        if (vehicle.getOrientation() == Orientation.HORIZONTAL) {

            int lastColumn = newColumn + vehicle.getLength() - 1;

            boolean isHumanHero =
                    humanPlayer != null &&
                            id.equals(humanPlayer.getHeroVehicleId());

            boolean isMachineHero =
                    machinePlayer != null &&
                            id.equals(machinePlayer.getHeroVehicleId());

            if (newColumn < 0 || lastColumn >= columns) {

                if (!isHumanHero && !isMachineHero) {
                    return false;
                }

                // Human Hero Car
                if (isHumanHero) {

                    if (vehicle.getRow() != humanPlayer.getExitRow()) {
                        return false;
                    }

                    if (humanPlayer.getExitColumn() >= columns) {

                        if (steps <= 0 || newColumn != columns) {
                            return false;
                        }

                    } else {

                        if (steps >= 0 || lastColumn != -1) {
                            return false;
                        }
                    }
                }

                // Machine Hero Car
                if (isMachineHero) {

                    if (vehicle.getRow() != machinePlayer.getExitRow()) {
                        return false;
                    }

                    if (machinePlayer.getExitColumn() >= columns) {

                        if (steps <= 0 || newColumn != columns) {
                            return false;
                        }

                    } else {

                        if (steps >= 0 || lastColumn != -1) {
                            return false;
                        }
                    }
                }
            }

        } else {

            // Vertical vehicles cannot leave the board
            int lastRow = newRow + vehicle.getLength() - 1;

            if (newRow < 0 || lastRow >= rows) {
                return false;
            }
        }

        // Check every cell along the movement path
        for (int i = 1; i <= Math.abs(steps); i++) {

            int checkRow = vehicle.getRow();
            int checkColumn = vehicle.getColumn();

            if (vehicle.getOrientation() == Orientation.HORIZONTAL) {

                if (steps > 0) {
                    checkColumn += vehicle.getLength() - 1 + i;
                } else {
                    checkColumn -= i;
                }

            } else {

                if (steps > 0) {
                    checkRow += vehicle.getLength() - 1 + i;
                } else {
                    checkRow -= i;
                }
            }

            if (checkRow >= 0 && checkRow < rows &&
                    checkColumn >= 0 && checkColumn < columns) {

                if (isCellOccupied(checkRow, checkColumn, id)) {
                    return false;
                }
            }
        }

        return true;
    }

    // Save board to file
    public void saveBoard(String fileName) {

        try {

            FileWriter writer = new FileWriter(fileName);

            for (int i = 0; i < vehicles.size(); i++) {

                Vehicle vehicle = vehicles.get(i);

                writer.write(
                        vehicle.getId() + "," +
                                vehicle.getRow() + "," +
                                vehicle.getColumn() + "," +
                                vehicle.getLength() + "," +
                                vehicle.getOrientation()
                );

                writer.write("\n");
            }

            writer.close();

            System.out.println("Board saved successfully!");

        } catch (IOException e) {

            System.out.println("Error saving board!");
        }
    }

    // Load board from file
    public boolean loadBoard(String fileName) {

        ArrayList<Vehicle> loadedVehicles = new ArrayList<>();
        Board temporaryBoard = new Board(rows, columns);

        try {

            File file = new File(fileName);
            Scanner scanner = new Scanner(file);

            while (scanner.hasNextLine()) {

                String line = scanner.nextLine().trim();

                if (line.isEmpty()) {
                    continue;
                }

                String[] data = line.split(",");

                if (data.length != 5) {
                    System.out.println("Invalid board file!");
                    scanner.close();
                    return false;
                }

                String id = data[0].trim();
                int row = Integer.parseInt(data[1].trim());
                int column = Integer.parseInt(data[2].trim());
                int length = Integer.parseInt(data[3].trim());

                Orientation orientation =
                        Orientation.valueOf(data[4].trim());

                Vehicle vehicle = new Vehicle(
                        id, row, column, length, orientation
                );

                int oldCount = temporaryBoard.getVehicleCount();

                temporaryBoard.addVehicle(vehicle);

                if (temporaryBoard.getVehicleCount() == oldCount) {
                    System.out.println("Invalid vehicle in board file!");
                    scanner.close();
                    return false;
                }

                loadedVehicles.add(vehicle);
            }

            scanner.close();

            if (loadedVehicles.isEmpty()) {
                System.out.println("Board file is empty!");
                return false;
            }

            // Replace current board after successful validation
            vehicles.clear();
            vehicles.addAll(loadedVehicles);

            // Save the newly loaded starting configuration
            saveStartingConfiguration();

            System.out.println("Board loaded successfully!");

            return true;

        } catch (IOException | IllegalArgumentException e) {

            System.out.println("Error loading board file!");
            return false;
        }
    }
}

