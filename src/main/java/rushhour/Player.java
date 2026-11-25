
package rushhour;

/**
 * Represents a player and their assigned Hero Car and exit.
 */
public class Player {

    private final String name;
    private final String heroVehicleId;
    private final int exitRow;
    private final int exitColumn;

    /**
     * Creates a player with a name, Hero Car and exit position.
     */
    public Player(String name, String heroVehicleId, int exitRow, int exitColumn) {

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Player name cannot be empty!");
        }

        if (heroVehicleId == null || heroVehicleId.trim().isEmpty()) {
            throw new IllegalArgumentException("Hero vehicle ID cannot be empty!");
        }

        if (exitRow < 0) {
            throw new IllegalArgumentException("Invalid exit row!");
        }

        if (exitColumn < -1) {
            throw new IllegalArgumentException("Invalid exit column!");
        }

        this.name = name;
        this.heroVehicleId = heroVehicleId;
        this.exitRow = exitRow;
        this.exitColumn = exitColumn;
    }

    // Getters
    public String getName() {
        return name;
    }

    public String getHeroVehicleId() {
        return heroVehicleId;
    }

    public int getExitRow() {
        return exitRow;
    }

    public int getExitColumn() {
        return exitColumn;
    }
}
