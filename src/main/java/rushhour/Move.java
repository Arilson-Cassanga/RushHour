package rushhour;

/**
 * Represents a move made by sliding a vehicle.
 */
public class Move {

    private final String vehicleId;
    private final int steps;

    /**
     * Creates a move for a vehicle and the number of cells to move.
     */
    public Move(String vehicleId, int steps) {

        if (vehicleId == null || vehicleId.trim().isEmpty()) {
            throw new IllegalArgumentException("Vehicle ID cannot be empty!");
        }

        if (steps == 0) {
            throw new IllegalArgumentException("Move steps cannot be zero!");
        }

        this.vehicleId = vehicleId;
        this.steps = steps;
    }

    public String getVehicleId() {
        return vehicleId;
    }

    public int getSteps() {
        return steps;
    }
}
