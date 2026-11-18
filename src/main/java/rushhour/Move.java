
package rushhour;

public class Move {

    private final String vehicleId;
    private final int steps;

    public Move(String vehicleId, int steps) {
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
