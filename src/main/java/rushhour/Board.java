package rushhour;
import java.util.ArrayList;

public class Board {

    private int rows;
    private int columns;
    private ArrayList<Vehicle> vehicles;
    private String targetVehicleId;
    private int exitRow;



    public Board(int rows, int columns) {
        this.rows = rows;
        this.columns = columns;
        this.vehicles = new ArrayList<>();
    }

    public void addVehicle(Vehicle vehicle) {

        // Check the starting position
        if (vehicle.getRow() < 0 ||
                vehicle.getColumn() < 0 ||
                vehicle.getRow() >= rows ||
                vehicle.getColumn() >= columns) {

            System.out.println("Car is outside the board!");
            return;
        }

        // Check the end of the car
        if (vehicle.getOrientation() == Orientation.HORIZONTAL) {

            int lastColumn = vehicle.getColumn() + vehicle.getLength() - 1;

            if (lastColumn >= columns) {
                System.out.println("Car is outside the board!");
                return;
            }

        } else if (vehicle.getOrientation() == Orientation.VERTICAL) {

            int lastRow = vehicle.getRow() + vehicle.getLength() - 1;

            if (lastRow >= rows) {
                System.out.println("Car is outside the board!");
                return;
            }
        }

        // Check each car already on the board
        for (int k = 0; k < vehicles.size(); k++) {

            Vehicle existingCar = vehicles.get(k);

            // Check each cell of the new car
            for (int i = 0; i < vehicle.getLength(); i++) {

                int newRow = vehicle.getRow();
                int newColumn = vehicle.getColumn();

                if (vehicle.getOrientation() == Orientation.HORIZONTAL) {
                    newColumn += i;
                } else {
                    newRow += i;
                }

                // Check each cell of the existing car
                for (int j = 0; j < existingCar.getLength(); j++) {

                    int existingRow = existingCar.getRow();
                    int existingColumn = existingCar.getColumn();

                    if (existingCar.getOrientation() == Orientation.HORIZONTAL) {
                        existingColumn += j;
                    } else {
                        existingRow += j;
                    }

                    // Reject if both cars occupy the same cell
                    if (newRow == existingRow &&
                            newColumn == existingColumn) {

                        System.out.println("Car overlaps another car!");
                        return;
                    }
                }
            }
        }

        // Add the car if all checks passed
        vehicles.add(vehicle);
    }


    public int getVehicleCount() {
        return vehicles.size();
    }

    public void showVehicleIds() {
        for (int i = 0; i < vehicles.size(); i++) {
            Vehicle vehicle = vehicles.get(i);


                    System.out.printf("%-1s - %-10s - Length: %d%n",
                            vehicle.getId(),
                            vehicle.getOrientation(),
                            vehicle.getLength());
                }

    }


    public void display() {

        // Go through each row
        for (int row = 0; row < rows; row++) {

            // Go through each column
            for (int column = 0; column < columns; column++) {

                // Start with an empty cell
                String cell = ".";

                // Check all the cars
                for (int i = 0; i < vehicles.size(); i++) {

                    Vehicle vehicle = vehicles.get(i);

                    // If the car is horizontal
                    if (vehicle.getOrientation() == Orientation.HORIZONTAL) {

                        // Find where the car ends
                        int lastColumn = vehicle.getColumn()
                                + vehicle.getLength() - 1;

                        // Check if the car is in this cell
                        if (row == vehicle.getRow()
                                && column >= vehicle.getColumn()
                                && column <= lastColumn) {

                            cell = vehicle.getId();
                            break;
                        }

                    } else if (vehicle.getOrientation() == Orientation.VERTICAL) {

                        // If the car is vertical, check the rows
                        int lastRow = vehicle.getRow()
                                + vehicle.getLength() - 1;

                        // Check if the car is in this cell
                        if (column == vehicle.getColumn()
                                && row >= vehicle.getRow()
                                && row <= lastRow) {

                            cell = vehicle.getId();
                            break;
                        }
                    }
                }

                // Print the car or a dot
                System.out.print(cell + " ");
            }

            // Go to the next row
            System.out.println();
        }
    }


    public Vehicle findVehicle(String id) {

        for (int i = 0; i < vehicles.size(); i++) {

            Vehicle vehicle = vehicles.get(i);

            if (vehicle.getId().equals(id)) {
                return vehicle;
            }
        }

        return null;
    }

    public void moveVehicle(String id, int steps) {

        // 1. Find the car
        Vehicle vehicle = findVehicle(id);

        if (vehicle == null) {
            System.out.println("Vehicle not found!");
            return;
        }

        // 2. Calculate the new position
        int newRow = vehicle.getRow();
        int newColumn = vehicle.getColumn();

        if (vehicle.getOrientation() == Orientation.HORIZONTAL) {
            newColumn += steps;
        } else {
            newRow += steps;
        }

        // Check if this is the target vehicle
        boolean isTargetVehicle = vehicle.getId().equals(targetVehicleId);

        // 3. Check boundaries
        if (vehicle.getOrientation() == Orientation.HORIZONTAL) {

            int lastColumn = newColumn + vehicle.getLength() - 1;

            if (isTargetVehicle && steps > 0) {

                // Target can change row stop
                if (newRow != exitRow) {
                    System.out.println("Wrong exit row!");
                    return;
                }

                // Target can move beyond the right boundary
                if (newColumn < 0) {
                    System.out.println("Vehicle is outside!");
                    return;
                }

            } else {

                if (newColumn < 0 || lastColumn >= columns) {
                    System.out.println("Vehicle is outside!");
                    return;
                }
            }

        } else {

            int lastRow = newRow + vehicle.getLength() - 1;

            if (newRow < 0 || lastRow >= rows) {
                System.out.println("Vehicle is outside!");
                return;
            }
        }

        // 4. Check destination collisions
        for (int k = 0; k < vehicles.size(); k++) {

            Vehicle existingCar = vehicles.get(k);

            if (existingCar.getId().equals(id)) {
                continue;
            }

            // Check each cell of the proposed position
            for (int i = 0; i < vehicle.getLength(); i++) {

                int proposedRow = newRow;
                int proposedColumn = newColumn;

                if (vehicle.getOrientation() == Orientation.HORIZONTAL) {
                    proposedColumn += i;
                } else {
                    proposedRow += i;
                }

                // Check each cell of the existing car
                for (int j = 0; j < existingCar.getLength(); j++) {

                    int existingRow = existingCar.getRow();
                    int existingColumn = existingCar.getColumn();

                    if (existingCar.getOrientation() == Orientation.HORIZONTAL) {
                        existingColumn += j;
                    } else {
                        existingRow += j;
                    }

                    if (proposedRow == existingRow &&
                            proposedColumn == existingColumn) {

                        System.out.println("Car overlaps another car!");
                        return;
                    }
                }
            }
        }

        // 5. Check the movement path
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

            // Check other vehicles for an obstruction
            for (int k = 0; k < vehicles.size(); k++) {

                Vehicle existingCar = vehicles.get(k);

                if (existingCar.getId().equals(id)) {
                    continue;
                }

                for (int j = 0; j < existingCar.getLength(); j++) {

                    int existingRow = existingCar.getRow();
                    int existingColumn = existingCar.getColumn();

                    if (existingCar.getOrientation() == Orientation.HORIZONTAL) {
                        existingColumn += j;
                    } else {
                        existingRow += j;
                    }

                    if (checkRow == existingRow &&
                            checkColumn == existingColumn) {

                        System.out.println("Path is blocked!");
                        return;
                    }
                }
            }
        }

        // 6. Update the actual position
        vehicle.setRow(newRow);
        vehicle.setColumn(newColumn);

        // 7. Check if the player has won
        if (hasWon()) {
                System.out.println("GAME OVER! YOU WON!");
            return;
        }

        System.out.println("Vehicle moved successfully!");
    }


    public void setTargetVehicle(String id) {

        Vehicle vehicle = findVehicle(id);

        if (vehicle == null) {
            System.out.println("Vehicle not found!");
            return;
        }

        if (vehicle.getOrientation() != Orientation.HORIZONTAL) {
            System.out.println("Target vehicle must be horizontal!");
            return;
        }

        targetVehicleId = id;
        exitRow = vehicle.getRow();

        System.out.println("Target vehicle selected: " + id);
    }



    public boolean hasWon() {

        Vehicle vehicle = findVehicle(targetVehicleId);

        if (vehicle == null) {
            return false;
        }

        if (vehicle.getColumn() >= columns) {
            return true;
        }

        return false;
    }
}



