package rushhour;
import java.io.FileWriter;
import java.io.IOException;
import java.io.File;
import java.util.Scanner;
import java.util.ArrayList;


/**
 * Represents the game board for the two-player Rush Hour game.
 * Manages vehicles, player configuration, movement validation,
 * possible moves, and winning conditions.
 */
public class Board {

    private int rows;
    private int columns;
    private ArrayList<Vehicle> vehicles;
    private Player humanPlayer;
    private Player machinePlayer;
    private ArrayList<Vehicle> startingVehicles;

    /**
     * Creates an empty board with the given dimensions.
     *
     * @param rows number of rows
     * @param columns number of columns
     */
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


    /**
     * Returns copies of the vehicles so callers cannot directly change
     * the board's internal vehicle list or vehicle positions.
     *
     * @return a list containing copies of the board's vehicles
     */
    public ArrayList<Vehicle> getVehicles() {

        ArrayList<Vehicle> copies = new ArrayList<>();

        for (int i = 0; i < vehicles.size(); i++) {

            Vehicle vehicle = vehicles.get(i);

            Vehicle copy = new Vehicle(
                    vehicle.getId(),
                    vehicle.getRow(),
                    vehicle.getColumn(),
                    vehicle.getLength(),
                    vehicle.getOrientation()
            );

            copies.add(copy);
        }

        return copies;
    }

    public Player getHumanPlayer() {
        return humanPlayer;
    }

    public Player getMachinePlayer() {
        return machinePlayer;
    }


    /**
     * Configures the human and machine players for the game.
     * Validates their Hero Cars and exit coordinates before
     * assigning them to the board.
     *
     * @param human the human player
     * @param machine the machine player
     */


    public void setPlayers(Player human, Player machine) {

        if (human == null || machine == null) {
            System.out.println("Invalid players!");
            return;
        }

        if (human.getHeroVehicleId().equals(machine.getHeroVehicleId())) {
            System.out.println("Players must have different Hero Cars!");
            return;
        }

        if (human.getExitRow() < 0 || human.getExitRow() >= rows ||
                machine.getExitRow() < 0 || machine.getExitRow() >= rows) {
            System.out.println("Invalid exit row!");
            return;
        }

        if (human.getExitColumn() != columns ||
                machine.getExitColumn() != -1) {
            System.out.println("Invalid exit configuration!");
            return;
        }

        this.humanPlayer = human;
        this.machinePlayer = machine;
    }


    /**
     * Adds a vehicle if its ID, size, position and occupied cells are valid.
     *
     * @param vehicle vehicle to add
     */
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

        // test
       // System.out.println("Vehicle added successfully!");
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

    /**
     * Moves a vehicle along its fixed orientation if the path is clear.
     * A Hero Car may leave the board only through its assigned exit.
     *
     * @param id ID of the vehicle to move
     * @param steps number of cells to move; positive or negative by direction
     * @return true if the move was completed, otherwise false
     */
    public boolean moveVehicle(String id, int steps) {

        Vehicle vehicle = findVehicle(id);

        if (vehicle == null) {
            System.out.println("Vehicle not found!");
            return false;
        }

        if (steps == 0) {
            System.out.println("Movement steps cannot be zero!");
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


    /**
     * Checks whether the specified player's Hero Car has left through its exit.
     *
     * @param player player whose win condition is checked
     * @return true if that player has won
     */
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
        // for test
        // System.out.println("Starting configuration saved!");
    }

    /** Restores the vehicle positions saved as the starting configuration. */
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

    /**
     * Generates every legal one-turn move for all vehicles on the board.
     * The machine player uses this list to choose a random move.
     *
     * @return all valid vehicle-and-distance moves
     */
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

    /**
     * Checks board boundaries, exit rules and every cell along a proposed path.
     *
     * @param id ID of the vehicle to move
     * @param steps number of cells to move
     * @return true if the proposed move is legal
     */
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

    /**
     * Saves the current vehicle layout as comma-separated text records.
     *
     * @param fileName path of the file to create or overwrite
     */
    public void saveBoard(String fileName) {

        try (FileWriter writer = new FileWriter(fileName)) {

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

            // need for text
            // System.out.println("Board saved successfully!");

        } catch (IOException e) {

            System.out.println("Error saving board!");
            e.printStackTrace();
        }
    }


    /**
     * Loads and validates a vehicle layout before replacing the current board.
     * The loaded layout also becomes the new starting configuration.
     *
     * @param fileName path of the board file
     * @return true if the file was loaded successfully
     */
    public boolean loadBoard(String fileName) {

        ArrayList<Vehicle> loadedVehicles = new ArrayList<>();
        Board temporaryBoard = new Board(rows, columns);

        try (Scanner scanner = new Scanner(new File(fileName))) {

            while (scanner.hasNextLine()) {

                String line = scanner.nextLine().trim();

                if (line.isEmpty()) {
                    continue;
                }

                String[] data = line.split(",");

                if (data.length != 5) {
                    System.out.println("Invalid board file!");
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
                    return false;
                }

                loadedVehicles.add(vehicle);
            }

            if (loadedVehicles.isEmpty()) {
                System.out.println("Board file is empty!");
                return false;
            }

            // Replace current board after successful validation
            vehicles.clear();
            vehicles.addAll(loadedVehicles);

            // Save the newly loaded starting configuration
            saveStartingConfiguration();

            // for test
            //System.out.println("Board loaded successfully!");

            return true;

        } catch (IOException | IllegalArgumentException e) {

            System.out.println("Error loading board file!");
            e.printStackTrace();
            return false;
        }
    }

}


