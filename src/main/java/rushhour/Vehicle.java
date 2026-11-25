package rushhour;

/**
 * Represents a vehicle on the Rush Hour board.
 * Each vehicle has a fixed length and orientation.
 */
public class Vehicle {

    private final String id;
    private int row;
    private int column;
    private final int length;
    private final Orientation orientation;

    /**
     * Creates a vehicle with its initial position and properties.
     */
    public Vehicle(String id, int row, int column, int length, Orientation orientation) {

        this.id = id;
        this.row = row;
        this.column = column;
        this.length = length;
        this.orientation = orientation;
    }

    public String getId() {
        return id;
    }

    public int getLength() {
        return length;
    }

    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column;
    }

    public Orientation getOrientation() {
        return orientation;
    }

    public void setRow(int row) {
        this.row = row;
    }

    public void setColumn(int column) {
        this.column = column;
    }
}