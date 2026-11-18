package rushhour;

import java.util.ArrayList;
import java.util.Random;

public class MachinePlayer {

    private Random random;

    public MachinePlayer() {
        random = new Random();
    }

    // Generate all valid moves and select one randomly
    public Move chooseMove(Board board) {

        ArrayList<Move> validMoves = board.getAllValidMoves();

        if (validMoves.isEmpty()) {
            return null;
        }

        int index = random.nextInt(validMoves.size());

        return validMoves.get(index);
    }

    // Execute the selected move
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
