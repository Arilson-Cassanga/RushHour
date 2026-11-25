
package rushhour;

public class MachinePlayer {

    private final MoveSelectionStrategy strategy;

    public MachinePlayer() {
        strategy = new RandomMoveSelectionStrategy();
    }

    public Move chooseMove(Board board) {
        return strategy.chooseMove(board);
    }

    public void makeMove(Board board) {

        Move move = chooseMove(board);

        if (move == null) {
            System.out.println("Machine has no valid moves!");
            return;
        }

        System.out.println("\nMachine selected:");
        System.out.println("Vehicle: " + move.getVehicleId());
        System.out.println("Steps: " + move.getSteps());

        board.moveVehicle(move.getVehicleId(), move.getSteps());
    }
}

