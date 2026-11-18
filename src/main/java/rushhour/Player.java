package rushhour;
import java.util.ArrayList;

public class Player {

    private final String name;
    private final String heroVehicleId;
    private final int exitRow;
    private final int exitColumn;

    public Player(String name, String heroVehicleId, int exitRow, int exitColumn) {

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


